#!/bin/bash

# stop running container
docker container stop uauthorbot-rasa

# remove the container anticpating rebuild
docker container rm uauthorbot-rasa

# Remove image of the container
docker image rm utahbmi/uauthorbot-rasa

# Rebuild the image of the container using Dockerfile
docker build -t utahbmi/uauthorbot-rasa .

# Create a new container from the image
docker run -p 5005:5005 --add-host=docker:127.0.0.1 --name uauthorbot-rasa -d utahbmi/uauthorbot-rasa
