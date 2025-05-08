FROM ubuntu:20.04

# Installiere logrotate und cron
RUN apt-get update && apt-get install -y logrotate cron

# Kopiere deine Logrotate-Konfigurationsdatei
COPY logrotate.conf /etc/logrotate.conf

# Kopiere eine einfache cron-Job-Datei, die logrotate täglich ausführt
COPY logrotate-cron /etc/cron.d/logrotate

# Stelle sicher, dass die Cron-Datei richtige Berechtigungen hat
RUN chmod 0644 /etc/cron.d/logrotate

# Cron-Daemon starten
CMD cron && tail -f /dev/null
