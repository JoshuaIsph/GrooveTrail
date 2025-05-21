FROM python:3.12-slim

# Set working directory early
WORKDIR /app

# Prevents Python from writing .pyc files and enables better logging
ENV PYTHONDONTWRITEBYTECODE=1
ENV PYTHONUNBUFFERED=1

# Install dependencies first to use cache
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# Now copy source code
COPY src/ ./src

# Run FastAPI with uvicorn
CMD ["uvicorn", "api_manager:app", "--host", "0.0.0.0", "--port", "8000", "--app-dir", "src"]
