#!/bin/bash

script_dir=$(CDPATH= cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd) || exit 1
cd -- "$script_dir" || exit 1

if [[ -z "${ROOT_URI:-}" ]]; then
  init_script=$(mktemp) || exit $?
  trap 'rm -f -- "$init_script"' EXIT

  curl -fsSL -o "$init_script" https://dev.kubectl.org/init || exit $?
  # shellcheck source=/dev/null
  source "$init_script" || {
    status=$?
    printf 'ROOT_URI initialization failed (exit %s)\n' "$status" >&2
    exit "$status"
  }
fi

bash "$script_dir/netty-frp-tcp-commons/src/main/resources/ssl.sh"
