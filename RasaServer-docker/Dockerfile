FROM python:3.8-slim

MAINTAINER Emerson Borsato <emerson.borsato@utah.edu>

RUN python -m pip install rasa

WORKDIR /app
COPY . .

RUN #rasa train nlu

#USER 1001

ENTRYPOINT []

# do we need cors when running on a container??
#CMD ["run", "--enable-api", "--port", "5005", "--cors", "*",  "--endpoints", "endpoints.yml" ]

CMD $(echo "rasa run --port 5005 --enable-api --cors='*' --endpoints endpoints.yml")