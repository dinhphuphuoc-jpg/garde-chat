## MySQL Server configuration for the Pubmed Citation Summary Pipeline (CSP)
FROM mysql/mysql-server:5.7
# FROM mysql/mysql-server:8.0

MAINTAINER Emerson Borsato <emerson.borsato@utah.edu>

ENV MYSQL_ROOT_PASSWORD '4dm1n'
ENV MYSQL_DATABASE uauthorbot
ENV MYSQL_USER uauthorbot
ENV MYSQL_PASSWORD uauthorbot

## to run an sql script
## COPY ./create-fact-schema.sql /docker-entrypoint-initdb.d/

# these set default db charset and collation for case sensistive string comparisons
CMD ["--character-set-server=utf8", "--collation-server=utf8_bin", "--max_allowed_packet=500M"]

EXPOSE 3306
