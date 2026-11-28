#!/usr/bin/env bash

mkdir -p ../src/main/resources/certs

openssl genpkey \
    -algorithm RSA \
    -out ../src/main/resources/certs/private.pem \
    -pkeyopt rsa_keygen_bits:2048

openssl rsa \
    -pubout \
    -in ../src/main/resources/certs/private.pem \
    -out ../src/main/resources/certs/public.pem