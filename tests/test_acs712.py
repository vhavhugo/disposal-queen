import importlib.util
from pathlib import Path
import sys
import types
import unittest
from unittest.mock import patch


class FakePin:
    def __init__(self, number):
        self.number = number


class FakeADC:
    ATTN_11DB = 3
    pin_uv = 1_500_000
    readings = None

    def __init__(self, pin):
        if pin.number == 34:
            raise ValueError("invalid pin")
        self.attenuation = None

    def atten(self, value):
        self.attenuation = value

    def read_uv(self):
        if FakeADC.readings is not None:
            return next(FakeADC.readings)
        return FakeADC.pin_uv


class Acs712Test(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        spec = importlib.util.spec_from_file_location(
            "acs712_test_driver", Path(__file__).resolve().parents[1] / "acs712.py"
        )
        cls.driver = importlib.util.module_from_spec(spec)
        with patch.dict(sys.modules, {"machine": types.SimpleNamespace(ADC=FakeADC, Pin=FakePin)}):
            spec.loader.exec_module(cls.driver)

    def sensor(self):
        FakeADC.readings = None
        return self.driver.ACS712(1, 0.066, 0.6, 30, samples=4)

    def test_floating_pin_is_rejected_even_with_plausible_average(self):
        sensor = self.sensor()
        FakeADC.readings = iter([1_500_000] * 4 + [1_800_000] * 4 + [1_500_000] * 12)
        with self.assertRaisesRegex(OSError, "instável"):
            sensor.calibrate_zero()
        self.assertIsNone(sensor.zero_voltage)

    def test_uses_11db_attenuation(self):
        self.assertEqual(self.sensor().adc.attenuation, FakeADC.ATTN_11DB)

    def test_pin_without_adc_is_reported(self):
        with self.assertRaisesRegex(OSError, "GPIO 34"):
            self.driver.ACS712(34, 0.066, 0.6, 30)

    def test_current_from_divided_voltage(self):
        sensor = self.sensor()
        FakeADC.pin_uv = 1_500_000
        sensor.calibrate_zero()
        self.assertAlmostEqual(sensor.zero_voltage, 2.5)
        FakeADC.pin_uv = 1_539_600
        self.assertAlmostEqual(sensor.read(), 1.0, places=6)

    def test_zero_outside_expected_range_is_rejected(self):
        sensor = self.sensor()
        FakeADC.pin_uv = 992_000
        with self.assertRaisesRegex(OSError, "Zero do ACS712 fora"):
            sensor.calibrate_zero()
        with self.assertRaisesRegex(OSError, "não calibrado"):
            sensor.read()

    def test_reading_beyond_rated_current_is_rejected(self):
        sensor = self.sensor()
        FakeADC.pin_uv = 1_500_000
        sensor.calibrate_zero()
        FakeADC.pin_uv = 0
        with self.assertRaisesRegex(OSError, "fora da faixa"):
            sensor.read()


if __name__ == "__main__":
    unittest.main()
