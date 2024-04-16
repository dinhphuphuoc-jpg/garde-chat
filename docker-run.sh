#!/bin/bash

# print date
date
now=$(date +"%Y%m%d_%H%M%S")
# Create a new container from the image
# foreground run - great for development. Container is created for run, deleted when finished. Redirected I/O (via -a[])
#
docker run -p 8080:8080 --name uauthorbot-webapp -d \
        -e "SPRING_PROFILES_ACTIVE=dockerpostgresql" \
        --network=uauthorbotNetwork \
        --network-alias uauthorbotapp \
        uauthorbot/uauthorbot-webapp
