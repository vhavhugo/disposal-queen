import importlib.util
from pathlib import Path
import sys
import types
import unittest
from unittest.mock import patch


class FakePin:
    IN = 0
    OUT = 1
    bits = []

    def __init__(self, number, mode, value=None):
        self.level = value
        self.mode = mode

    def value(self, level=None):
        if level is not None:
            self.level = level
        elif self.mode == self.IN:
            return self.bits.pop(0)
        return self.level


class Max6675Test(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        fake_time = types.SimpleNamespace(sleep_ms=lambda _: None, sleep_us=lambda _: None)
        spec = importlib.util.spec_from_file_location(
            "max6675_test_driver", Path(__file__).resolve().parents[1] / "max6675.py"
        )
        cls.driver = importlib.util.module_from_spec(spec)
        with patch.dict(sys.modules, {"machine": types.SimpleNamespace(Pin=FakePin), "time": fake_time}):
            spec.loader.exec_module(cls.driver)

    def read_frame(self, frame):
        FakePin.bits = [(frame >> bit) & 1 for bit in range(15, -1, -1)]
        sensor = self.driver.MAX6675(14, 15, 12)
        return sensor

    def test_temperature_and_chip_select(self):
        sensor = self.read_frame(101 << 3)
        self.assertEqual(sensor.read(), 25.25)
        self.assertEqual(sensor.chip_select.level, 1)

    def test_open_thermocouple_is_an_error(self):
        sensor = self.read_frame(0x0004)
        with self.assertRaisesRegex(OSError, "desconectado"):
            sensor.read()
        self.assertEqual(sensor.chip_select.level, 1)

    def test_invalid_frame_is_an_error(self):
        sensor = self.read_frame(0x8000)
        with self.assertRaisesRegex(OSError, "inválida"):
            sensor.read()

    def test_tristate_low_bit_is_ignored(self):
        sensor = self.read_frame((101 << 3) | 1)
        self.assertEqual(sensor.read(), 25.25)


if __name__ == "__main__":
    unittest.main()
