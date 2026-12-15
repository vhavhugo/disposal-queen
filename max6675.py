from machine import Pin
import time


class MAX6675:
    def __init__(self, clock, chip_select, data):
        self.clock = Pin(clock, Pin.OUT, value=0)
        self.chip_select = Pin(chip_select, Pin.OUT, value=1)
        self.data = Pin(data, Pin.IN)
        time.sleep_ms(220)

    def read(self):
        value = 0
        self.clock.value(0)
        self.chip_select.value(0)
        try:
            time.sleep_us(1)
            for _ in range(16):
                value = (value << 1) | self.data.value()
                self.clock.value(1)
                time.sleep_us(1)
                self.clock.value(0)
                time.sleep_us(1)
        finally:
            self.chip_select.value(1)

        if value & 0x4:
            raise OSError("Termopar MAX6675 desconectado")
        if value & 0x8002:
            raise OSError("Leitura MAX6675 inválida")
        return ((value >> 3) & 0xFFF) * 0.25
