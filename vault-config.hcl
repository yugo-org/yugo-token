storage "file" {
  path = "./vault-data"
}

listener "tcp" {
  address = "0.0.0.0:8202"
  tls_disable = true
}

ui = true
disable_mlock = true

# Development settings
log_level = "Debug"
default_lease_ttl = "168h"
max_lease_ttl = "720h"
