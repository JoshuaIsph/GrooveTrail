# Use a Python 3.11 slim image as the base image
FROM python:3.11-slim

# Set the working directory in the container
WORKDIR /app

# Copy only the requirements.txt to leverage Docker layer caching
COPY requirements.txt .

# Install the dependencies. This layer is cached if requirements.txt doesn't change
RUN pip install --no-cache-dir -r requirements.txt

# Now copy the rest of your application files
COPY . .
COPY wait-for-services.sh /app/wait-for-services.sh


# Set the default command to run your application
CMD ["python", "init.py"]
