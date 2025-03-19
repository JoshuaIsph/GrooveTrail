import os
import subprocess
import time

MP3_FILE = "/app/music/song.mp3"


def run_command(command):
   
    """Run a shell command."""
    try:
        subprocess.run(command, shell=True, check=True)
    except subprocess.CalledProcessError as e:
        print(f"[!] Error occurred while running command: {e}")

def play_music(mp3_file):
    """Play music using mpg123."""
    if not os.path.isfile(mp3_file):
        print(f"[!] MP3 file not found: {mp3_file}")
        return

    print(f"[+] Playing music: {mp3_file}")
    run_command(f"mpg123 '{mp3_file}'")

if __name__ == "__main__":
    play_music(MP3_FILE)   
    while True: 
        print("running...")
        time.sleep(3)
        
