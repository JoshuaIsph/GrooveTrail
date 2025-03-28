import yaml
import os

CONFIG_FILE = "./conf/conf.yaml"

def load_config():
    if not os.path.exists(CONFIG_FILE):
        return {}
    with open(CONFIG_FILE, "r") as f:
        return yaml.safe_load(f)

def save_config(config):
    with open(CONFIG_FILE, "w") as f:
        yaml.dump(config, f)

def update_bluetooth_mac(mac, name=""):
    config = load_config()
    config['bluetooth'] = {
        'device_name': name,
        'mac_address': mac
    }
    save_config(config)
