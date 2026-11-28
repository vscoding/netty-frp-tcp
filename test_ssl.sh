#!/bin/bash

if ! command -v openssl >/dev/null 2>&1; then
  printf 'openssl is required\n' >&2
  exit 1
fi

script_dir=$(CDPATH= cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd) || exit 1
ssl_dir="$script_dir/netty-frp-tcp-commons/src/main/resources/ssl"
ca_file="$ssl_dir/ca.crt"
client_cert="$ssl_dir/client/client.crt"
client_key="$ssl_dir/client/client.key"

for file in "$ca_file" "$client_cert" "$client_key"; do
  if [[ ! -f "$file" || ! -r "$file" ]]; then
    printf 'SSL file is not readable: %s\n' "$file" >&2
    exit 1
  fi
done

exec openssl s_client -connect localhost:7000 -showcerts -verify_return_error \
  -CAfile "$ca_file" \
  -cert "$client_cert" \
  -key "$client_key"
