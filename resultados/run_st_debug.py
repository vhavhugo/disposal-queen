import subprocess
import time
import os
import signal

cmd = ["streamlit", "run", "dashboard_resultados.py", "--server.port", "8503", "--server.address", "0.0.0.0", "--browser.gatherUsageStats", "false"]
process = subprocess.Popen(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)

print("Iniciando Streamlit para captura de logs...")
start_time = time.time()
while time.time() - start_time < 15:
    output = process.stdout.readline()
    if output:
        print(output.strip())
    error = process.stderr.readline()
    if error:
        print("ERROR:", error.strip())
    if process.poll() is not None:
        break

os.kill(process.pid, signal.SIGTERM)
print("Fim da captura.")
