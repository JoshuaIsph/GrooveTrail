import asyncio

from bleak import BleakScanner
from bleak import BleakScanner

async def run():
    print("trying to discover")
    devices = await BleakScanner.discover()
    for device in devices:
        print(f"Device: {device.name} ({device.address})")

asyncio.run(run())
