# MicroPython HX711 driver
# noinspection PyUnresolvedReferences,PyPackageRequirements
from machine import Pin
# noinspection PyUnresolvedReferences,PyPackageRequirements
import time


class HX711:
    def __init__(self, d_out, pd_sck, gain=128):
        self.pOUT = Pin(d_out, Pin.IN)
        self.pSCK = Pin(pd_sck, Pin.OUT)
        self.pSCK.value(0)
        self.gain = gain
        self.OFFSET = 0
        self.SCALE = 1
        time.sleep_us(10)

    def read(self):
        while self.pOUT.value() == 1:
            pass

        data = 0
        for i in range(24):
            self.pSCK.value(1)
            data = (data << 1) | self.pOUT.value()
            self.pSCK.value(0)

        self.pSCK.value(1)
        self.pSCK.value(0)

        # 2's complement
        if data & 0x800000:
            data -= 0x1000000

        return data

    def read_average(self, times=3):
        total_sum = 0
        for _ in range(times):
            total_sum += self.read()
        return total_sum / times

    def get_value(self, times=3):
        return self.read_average(times) - self.OFFSET

    def get_units(self, times=3):
        return self.get_value(times) / self.SCALE

    def tare(self, times=15):
        self.OFFSET = self.read_average(times)

    def set_scale(self, scale):
        self.SCALE = scale

    def set_offset(self, offset):
        self.OFFSET = offset
