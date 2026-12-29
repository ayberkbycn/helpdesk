#!/usr/bin/env bash
# NFR-01: the dashboard and the ticket list answer within 2 seconds (95th percentile)
# with 1,000 tickets in the database and 10 concurrent users (SRS assumption A1).
#
# Needs only bash, curl, awk and sort. The application must be running (docker compose up -d).
#
#   scripts/nfr01-load-test.sh seed      create the tickets through the API (expects an empty database)
#   scripts/nfr01-load-test.sh measure   run the two scenarios and print the result
#
# Settings (environment variables): BASE_URL, TICKETS, REQUESTS (per user and scenario), LIMIT (seconds).
set -u

BASE_URL="${BASE_URL:-http://127.0.0.1:8080}"
TICKETS="${TICKETS:-1000}"
REQUESTS="${REQUESTS:-30}"
LIMIT="${LIMIT:-2.0}"
SEED_WORKERS=8

# Ten concurrent users as in assumption A1: the manager, four technician sessions, five requester sessions.
# Only seven synthetic users exist, so some names are used by two sessions.
LIST_USERS="manager1 tech1 tech2 tech1 tech2 requester1 requester2 requester3 requester1 requester2"
# The dashboard is open to the manager only. Ten manager sessions at once is stricter than A1 (one manager).
DASHBOARD_USERS="manager1 manager1 manager1 manager1 manager1 manager1 manager1 manager1 manager1 manager1"

CATEGORIES=(HARDWARE NETWORK ACCOUNT_AND_ACCESS SOFTWARE CLASSROOM_EQUIPMENT)
PRIORITIES=(HIGH MEDIUM LOW)

call() {  # call METHOD PATH USER [JSON]  -> prints the response body
    if [ $# -ge 4 ]; then
        curl -s -X "$1" "$BASE_URL$2" -H "X-User: $3" -H "Content-Type: application/json" -d "$4"
    else
        curl -s -X "$1" "$BASE_URL$2" -H "X-User: $3"
    fi
}

ticket_count() {
    call GET /api/tickets manager1 | grep -o '"createdAt"' | wc -l | tr -d ' '
}

seed_one() {  # seed_one INDEX: creates one ticket and moves it to the status that belongs to its index
    local i=$1
    local owner="requester$(( i % 3 + 1 ))"
    local tech="tech$(( i % 2 + 1 ))"
    local category="${CATEGORIES[$(( i % 5 ))]}"
    local priority="${PRIORITIES[$(( i % 3 ))]}"
    local id
    id=$(call POST /api/tickets "$owner" "{\"title\": \"Load test ticket $i\", \"category\": \"$category\", \"description\": \"Synthetic ticket $i for the NFR-01 measurement\", \"location\": \"Building B, Room $(( i % 40 + 100 ))\"}" | sed -n 's/^{"id":\([0-9]*\).*/\1/p')
    if [ -z "$id" ]; then echo "ticket $i: not created" >&2; return 1; fi
    # Of every 20 tickets: 8 stay New without priority, 2 New with priority, 4 Assigned, 3 In Progress,
    # 2 Resolved, 1 Closed.
    local step=$(( i % 20 ))
    [ $step -lt 8 ] && return 0
    call PUT "/api/tickets/$id/priority" manager1 "{\"priority\": \"$priority\"}" > /dev/null
    [ $step -lt 10 ] && return 0
    call POST "/api/tickets/$id/assign" manager1 "{\"technician\": \"$tech\"}" > /dev/null
    [ $step -lt 14 ] && return 0
    call POST "/api/tickets/$id/start" "$tech" > /dev/null
    [ $step -lt 17 ] && return 0
    call POST "/api/tickets/$id/resolve" "$tech" "{\"note\": \"Solved during the load test\"}" > /dev/null
    [ $step -lt 19 ] && return 0
    call POST "/api/tickets/$id/confirm" "$owner" > /dev/null
}

seed() {
    local existing
    existing=$(ticket_count)
    if [ "$existing" != "0" ]; then
        echo "The database already has $existing tickets. Start from an empty one:"
        echo "  docker compose down -v && docker compose up -d"
        exit 1
    fi
    echo "Creating $TICKETS tickets with $SEED_WORKERS parallel workers ..."
    local started=$SECONDS
    for w in $(seq 1 $SEED_WORKERS); do
        (
            i=$w
            while [ $i -le "$TICKETS" ]; do seed_one $i; i=$(( i + SEED_WORKERS )); done
        ) &
    done
    wait
    echo "Done in $(( SECONDS - started )) s. Tickets in the database: $(ticket_count)"
    echo "Status of the tickets:"
    call GET /api/tickets manager1 | grep -o '"status":"[A-Z_]*"' | sort | uniq -c
}

run_scenario() {  # run_scenario NAME PATH "USER USER ..."  -> writes "user http_code seconds" lines to $OUT/NAME.txt
    local name=$1 path=$2 users=$3
    local n=0
    for user in $users; do
        n=$(( n + 1 ))
        (
            for r in $(seq 1 "$REQUESTS"); do
                echo "$user $(curl -s -o /dev/null -w '%{http_code} %{time_total}' "$BASE_URL$path" -H "X-User: $user")"
            done > "$OUT/$name.$n.part"
        ) &
    done
    wait
    cat "$OUT/$name".*.part > "$OUT/$name.txt"
    rm -f "$OUT/$name".*.part
}

summary() {  # summary LABEL FILE [USER-PATTERN]  -> one line; returns 1 if the limit is missed or a request failed
    local label=$1 file=$2 pattern=${3:-[a-z0-9]+}
    grep -E "^($pattern) " "$file" | awk '{print $3, $2}' | sort -n | awk -v label="$label" -v limit="$LIMIT" '
        { t[NR] = $1; if ($2 != 200) failed++ }
        END {
            if (NR == 0) { print label ": no samples"; exit 1 }
            p50 = t[int((NR * 50 + 99) / 100)]; p95 = t[int((NR * 95 + 99) / 100)]
            verdict = (p95 <= limit && failed == 0) ? "PASS" : "FAIL"
            printf "%-44s samples %4d  not-200 %d  median %.3f s  p95 %.3f s  max %.3f s  %s\n",
                   label, NR, failed, p50, p95, t[NR], verdict
            exit (verdict == "PASS") ? 0 : 1
        }'
}

measure() {
    OUT=$(mktemp -d)
    echo "NFR-01 measurement"
    echo "Date:        $(date '+%Y-%m-%d %H:%M:%S %z')"
    echo "Revision:    $(git rev-parse --short HEAD 2>/dev/null) ($(git rev-parse --abbrev-ref HEAD 2>/dev/null))"
    echo "Target:      $BASE_URL"
    echo "Docker:      $(docker info --format '{{.ServerVersion}}, {{.NCPU}} CPUs, {{.MemTotal}} bytes of memory' 2>/dev/null)"
    echo "Tickets:     $(ticket_count) in the database"
    echo "Load:        10 concurrent users, $REQUESTS requests each per scenario"
    echo "Limit:       95th percentile <= $LIMIT s"
    echo

    # Warm-up, not measured: the first requests after a start are slower (class loading, connection pool).
    for r in 1 2 3; do
        call GET /api/tickets manager1 > /dev/null
        call GET /api/tickets/dashboard manager1 > /dev/null
    done

    run_scenario list /api/tickets "$LIST_USERS"
    run_scenario dashboard /api/tickets/dashboard "$DASHBOARD_USERS"

    local result=0
    summary "Ticket list, all 10 users" "$OUT/list.txt" || result=1
    summary "  manager and technicians (all tickets)" "$OUT/list.txt" "manager1|tech1|tech2" || result=1
    summary "  requesters (own tickets)" "$OUT/list.txt" "requester1|requester2|requester3" || result=1
    summary "Dashboard, 10 manager sessions" "$OUT/dashboard.txt" || result=1
    echo
    if [ $result -eq 0 ]; then echo "RESULT: PASS (NFR-01 met)"; else echo "RESULT: FAIL (NFR-01 not met)"; fi
    rm -rf "$OUT"
    return $result
}

case "${1:-}" in
    seed) seed ;;
    measure) measure ;;
    *) echo "Usage: $0 seed | measure"; exit 2 ;;
esac
