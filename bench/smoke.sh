#!/usr/bin/env bash
# Vérifie que les 6 routes répondent avec la même forme de JSON, quel que soit le framework.
# Usage : bench/smoke.sh [base_url]
set -u
BASE=${1:-http://localhost:8080}
fail=0

check() {
  local label=$1 expected=$2; shift 2
  local out
  out=$("$@")
  if [[ "$out" == "$expected" ]]; then
    echo "OK   $label"
  else
    echo "FAIL $label : attendu '$expected', obtenu '$out'"
    fail=1
  fi
}

check "GET /authors (10)"              10  sh -c "curl -sf $BASE/authors | jq length"
check "GET /authors/1"                 "1 Hemingway null" sh -c "curl -sf $BASE/authors/1 | jq -r '\"\(.id) \(.lastname) \(.articles)\"'"
check "GET /authors/1/articles (10)"   10  sh -c "curl -sf $BASE/authors/1/articles | jq length"
check "GET /articles (>=100)"          true sh -c "curl -sf $BASE/articles | jq 'length >= 100'"
check "GET /articles/1 forme"          "1 old-man-sea-endurance 2024-01-01T10:00:00 1 Hemingway null" \
  sh -c "curl -sf $BASE/articles/1 | jq -r '\"\(.id) \(.slug) \(.publishedAt) \(.author.id) \(.author.lastname) \(.author.articles)\"'"
check "GET /articles/1 taille (313 o)" 313 sh -c "curl -sf -o /dev/null -w '%{size_download}' $BASE/articles/1"
check "POST /articles"                 "smoke-test 1" sh -c "curl -sf -X POST -H 'Content-Type: application/json' \
  -d '{\"title\":\"Smoke\",\"slug\":\"smoke-test\",\"content\":\"c\",\"publishedAt\":\"2025-01-01T10:00:00\",\"author\":{\"id\":1}}' \
  $BASE/articles | jq -r '\"\(.slug) \(.author.id)\"'"

exit $fail
