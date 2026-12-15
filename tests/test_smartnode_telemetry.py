import contextlib
import importlib.util
import io
import json
from pathlib import Path
import sys
import types
import unittest
from unittest.mock import patch


class FakePin:
    IN = 0
    OUT = 1
    IRQ_RISING = 1

    def __init__(self, number, mode=None):
        self.level = 0
        self.handler = None

    def value(self):
        return self.level

    def irq(self, trigger, handler):
        self.handler = handler

    def pulse(self, count=1):
        for _ in range(count):
            self.handler(self)


class FakeScale:
    def __init__(self, **_):
        self.reads = 0
        self.on_read = None

    def set_scale(self, _factor):
        pass

    def tare(self):
        pass

    def get_units(self, _times):
        self.reads += 1
        if self.on_read:
            self.on_read()
        return 1.234


class FakeThermocouple:
    def __init__(self, *_):
        self.error = None

    def read(self):
        if self.error:
            raise OSError(self.error)
        return 26.5


class FakeCurrentSensor:
    calibration_error = None

    def __init__(self, *_):
        self.error = None

    def calibrate_zero(self):
        if FakeCurrentSensor.calibration_error:
            raise OSError(FakeCurrentSensor.calibration_error)

    def read(self):
        if self.error:
            raise OSError(self.error)
        return 1.2345


class FakeMqttClient:
    def __init__(self, *_, **__):
        pass

    def set_callback(self, _callback):
        pass


MODULES = {
    "network": types.ModuleType("network"),
    "machine": types.SimpleNamespace(Pin=FakePin, reset=lambda: None),
    "umqtt": types.ModuleType("umqtt"),
    "umqtt.simple": types.SimpleNamespace(MQTTClient=FakeMqttClient),
    "hx711": types.SimpleNamespace(HX711=FakeScale),
    "max6675": types.SimpleNamespace(MAX6675=FakeThermocouple),
    "acs712": types.SimpleNamespace(ACS712=FakeCurrentSensor),
}


class SmartNodeTelemetryTest(unittest.TestCase):
    def load_node(self, calibration_error=None):
        FakeCurrentSensor.calibration_error = calibration_error
        spec = importlib.util.spec_from_file_location(
            "smartnode_telemetry_test", Path(__file__).resolve().parents[1] / "main.py"
        )
        module = importlib.util.module_from_spec(spec)
        with patch.dict(sys.modules, MODULES), contextlib.redirect_stdout(io.StringIO()):
            spec.loader.exec_module(module)
            return module.SmartNode()

    def read(self, node):
        with contextlib.redirect_stdout(io.StringIO()):
            return node.read_telemetry()

    def test_stable_reading_publishes_all_sensors(self):
        payload = self.read(self.load_node())
        self.assertEqual(payload, {
            "weight": 1.23,
            "isVibrating": False,
            "temperature": 26.5,
            "temperatureError": None,
            "current": 1.23,
            "currentError": None,
        })
        json.dumps(payload)

    def test_vibration_before_reading_skips_weight_but_keeps_telemetry(self):
        node = self.load_node()
        node.vibration_sensor.pulse(2)
        payload = self.read(node)
        self.assertTrue(payload["isVibrating"])
        self.assertIsNone(payload["weight"])
        self.assertEqual(node.scale.reads, 0)
        self.assertEqual(payload["temperature"], 26.5)
        self.assertEqual(payload["current"], 1.23)

    def test_isolated_pulse_is_ignored(self):
        node = self.load_node()
        node.vibration_sensor.pulse(1)
        payload = self.read(node)
        self.assertFalse(payload["isVibrating"])
        self.assertEqual(payload["weight"], 1.23)

    def test_vibration_during_reading_discards_weight(self):
        node = self.load_node()
        node.scale.on_read = lambda: node.vibration_sensor.pulse(3)
        payload = self.read(node)
        self.assertTrue(payload["isVibrating"])
        self.assertIsNone(payload["weight"])

    def test_high_level_means_vibration(self):
        node = self.load_node()
        node.vibration_sensor.level = 1
        self.assertTrue(self.read(node)["isVibrating"])

    def test_pulses_are_counted_per_reading(self):
        node = self.load_node()
        node.vibration_sensor.pulse(5)
        self.assertTrue(self.read(node)["isVibrating"])
        self.assertFalse(self.read(node)["isVibrating"])

    def test_current_calibration_failure_is_reported(self):
        node = self.load_node(calibration_error="Zero do ACS712 fora do esperado (1.65 V)")
        payload = self.read(node)
        self.assertIsNone(payload["current"])
        self.assertEqual(payload["currentError"], "Zero do ACS712 fora do esperado (1.65 V)")
        self.assertEqual(payload["weight"], 1.23)

    def test_sensor_read_failures_are_reported(self):
        node = self.load_node()
        node.current_sensor.error = "Corrente fora da faixa do ACS712"
        node.temperature_sensor.error = "Termopar MAX6675 desconectado"
        payload = self.read(node)
        self.assertIsNone(payload["current"])
        self.assertEqual(payload["currentError"], "Corrente fora da faixa do ACS712")
        self.assertIsNone(payload["temperature"])
        self.assertEqual(payload["temperatureError"], "Termopar MAX6675 desconectado")


if __name__ == "__main__":
    unittest.main()
