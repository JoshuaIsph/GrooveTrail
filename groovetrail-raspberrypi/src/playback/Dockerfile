# Step 1: Start from the base Python image
FROM arm64v8/python:3.11-slim

# Step 2: Set the working directory
WORKDIR /app

# Step 3: Copy requirements first (so Docker sees if they changed)
COPY requirements.txt .

# Step 4: Install OS dependencies (cached if the image doesn't change)
RUN apt-get update && apt-get install -y \
    mpg123 \
    pulseaudio \
    && rm -rf /var/lib/apt/lists/*

# Step 5: Install Python dependencies (cached if requirements.txt doesn't change)
RUN pip install --no-cache-dir -r requirements.txt

# Step 6: Copy your actual app source code
COPY music/ ./music
COPY src/ ./src

# Step 7: Run your app
CMD ["python", "src/playback_manager.py"]
