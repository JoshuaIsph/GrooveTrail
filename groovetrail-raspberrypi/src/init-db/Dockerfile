# init-db/Dockerfile
FROM python:3.11-slim

WORKDIR /app
COPY . .

RUN pip install sqlalchemy psycopg2-binary

CMD ["python", "init.py"]
