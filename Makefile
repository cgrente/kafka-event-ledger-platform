# Makefile for local development lifecycle management.
#
# Purpose:
#  - Provide a simple, memorable interface for managing Docker Compose
#  - Avoid long docker compose commands
#  - Standardize how the platform is started and stopped locally
#
# Usage:
#   make up        → start all infrastructure containers
#   make down      → stop and remove containers
#   make logs      → follow container logs
#   make ps        → list running containers
#   make restart   → restart the full stack

# Docker Compose command with explicit compose file path
COMPOSE = docker compose -f docker/docker-compose.yml

# Declare targets as phony to avoid filename conflicts
.PHONY: up down logs ps restart

# ------------------------
# Start infrastructure
# ------------------------
up:
	# Run all services in detached mode
	$(COMPOSE) up -d

# ------------------------
# Stop infrastructure
# ------------------------
down:
	# Stop and remove containers, networks, and volumes
	$(COMPOSE) down

# ------------------------
# View logs
# ------------------------
logs:
	# Follow logs from all containers
	# --tail limits output to the most recent lines
	$(COMPOSE) logs -f --tail=200

# ------------------------
# Container status
# ------------------------
ps:
	# Show running containers and exposed ports
	$(COMPOSE) ps

# ------------------------
# Full restart
# ------------------------
restart:
	# Clean restart: stop everything, then start fresh
	$(COMPOSE) down
	$(COMPOSE) up -d

reset-db:
	$(COMPOSE) down -v
	$(COMPOSE) up -d