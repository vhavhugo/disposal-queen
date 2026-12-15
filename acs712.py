from machine import ADC, Pin

ZERO_MIN_V = 2.0
ZERO_MAX_V = 3.0
ZERO_BATCHES = 5
ZERO_MAX_SPREAD_V = 0.1


class ACS712:
    def __init__(self, pin, sensitivity, divider_ratio, rated_current, samples=200):
        try:
            self.adc = ADC(Pin(pin))
        except ValueError:
            raise OSError("GPIO %d não tem ADC no ESP32-S3; use GPIO 1 a 10" % pin)
        self.adc.atten(ADC.ATTN_11DB)
        self.sensitivity = sensitivity
        self.divider_ratio = divider_ratio
        self.rated_current = rated_current
        self.samples = samples
        self.zero_voltage = None

    def sensor_voltage(self):
        total = 0
        for _ in range(self.samples):
            total += self.adc.read_uv()
        return total / self.samples / 1000000 / self.divider_ratio

    def calibrate_zero(self):
        voltages = [self.sensor_voltage() for _ in range(ZERO_BATCHES)]
        low, high = min(voltages), max(voltages)
        if high - low > ZERO_MAX_SPREAD_V:
            raise OSError("Sinal do ACS712 instável (%.2f a %.2f V); verifique a ligação" % (low, high))
        voltage = sum(voltages) / len(voltages)
        if not ZERO_MIN_V <= voltage <= ZERO_MAX_V:
            raise OSError("Zero do ACS712 fora do esperado (%.2f V); verifique a ligação" % voltage)
        self.zero_voltage = voltage

    def read(self):
        if self.zero_voltage is None:
            raise OSError("Zero do ACS712 não calibrado")
        current = (self.sensor_voltage() - self.zero_voltage) / self.sensitivity
        if abs(current) > self.rated_current * 1.1:
            raise OSError("Corrente fora da faixa do ACS712; verifique a ligação")
        return current
