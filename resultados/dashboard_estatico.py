import base64
import os

def generate_html_report():
    # Caminhos dos arquivos
    path_precisao = "grafico_precisao_metrologica.png"
    path_capex = "grafico_capex.png"
    
    # Função para converter imagem em Base64 (embutir no HTML)
    def img_to_base64(img_path):
        if os.path.exists(img_path):
            with open(img_path, "rb") as f:
                return base64.b64encode(f.read()).decode()
        return ""

    img1_b64 = img_to_base64(path_precisao)
    img2_b64 = img_to_base64(path_capex)

    html_content = f"""
    <!DOCTYPE html>
    <html lang="pt-br">
    <head>
        <meta charset="UTF-8">
        <title>Resultados Disposal Queen</title>
        <style>
            body {{ font-family: sans-serif; background: #f0f2f6; padding: 20px; color: #31333F; }}
            .container {{ max-width: 900px; margin: auto; background: white; padding: 30px; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }}
            h1 {{ color: #0e1117; border-bottom: 2px solid #2ecc71; padding-bottom: 10px; }}
            h2 {{ color: #2ecc71; margin-top: 30px; }}
            .metric-grid {{ display: flex; justify-content: space-between; margin-bottom: 30px; background: #f8f9fb; padding: 20px; border-radius: 8px; }}
            .metric {{ text-align: center; }}
            .metric-label {{ font-size: 0.9rem; color: #555; }}
            .metric-value {{ font-size: 1.5rem; font-weight: bold; color: #000; }}
            .chart-row {{ display: flex; flex-wrap: wrap; gap: 20px; justify-content: center; margin-top: 20px; }}
            .chart {{ flex: 1; min-width: 400px; text-align: center; }}
            .chart img {{ max-width: 100%; border-radius: 5px; border: 1px solid #ddd; }}
            .report-text {{ background: #fff; border-left: 5px solid #2ecc71; padding: 20px; font-family: serif; font-size: 1.1rem; line-height: 1.6; margin-top: 30px; }}
            table {{ width: 100%; border-collapse: collapse; margin-top: 20px; }}
            th, td {{ padding: 12px; border: 1px solid #ddd; text-align: left; }}
            th {{ background: #f8f9fb; }}
            .status-ok {{ color: green; font-weight: bold; }}
        </style>
    </head>
    <body>
        <div class="container">
            <h1>⚖️ Relatório de Resultados - Disposal Queen</h1>
            <p>Sincronizado com os dados experimentais da Dissertação.</p>

            <div class="metric-grid">
                <div class="metric"><div class="metric-label">Erro Metrológico</div><div class="metric-value">0.8%</div></div>
                <div class="metric"><div class="metric-label">Latência IoT</div><div class="metric-value">215 ms</div></div>
                <div class="metric"><div class="metric-label">Custo CAPEX</div><div class="metric-value">R$ 145,50</div></div>
                <div class="metric"><div class="metric-label">Range de Teste</div><div class="metric-value">5kg - 50kg</div></div>
            </div>

            <div class="chart-row">
                <div class="chart">
                    <h3>📈 Precisão Metrológica</h3>
                    <img src="data:image/png;base64,{img1_b64}" alt="Gráfico de Precisão">
                </div>
                <div class="chart">
                    <h3>💰 Viabilidade Financeira</h3>
                    <img src="data:image/png;base64,{img2_b64}" alt="Gráfico CAPEX">
                </div>
            </div>

            <h2>📋 Tabela de Requisitos (DSR)</h2>
            <table>
                <tr><th>Métrica</th><th>Obtido</th><th>Requisito</th><th>Status</th></tr>
                <tr><td>Incerteza</td><td>0.8%</td><td>&lt; 2.0%</td><td class="status-ok">✅ ATENDIDO</td></tr>
                <tr><td>Delay</td><td>215 ms</td><td>&lt; 1000 ms</td><td class="status-ok">✅ ATENDIDO</td></tr>
                <tr><td>Custo</td><td>R$ 145,50</td><td>&lt; R$ 500,00</td><td class="status-ok">✅ ATENDIDO</td></tr>
            </table>

            <h2>📝 Redação para o Capítulo 4</h2>
            <div class="report-text">
                Os resultados experimentais demonstram que o protótipo atinge erro de medição de 0,8%, 
                latência sistêmica de 215 ms e custo de implementação de R$ 145,50.
                <br><br>
                <b>4.1 Precisão Metrológica do Protótipo (Célula de Carga)</b><br>
                Os testes de bancada indicaram que a célula de carga obteve um erro relativo máximo de 0,8% 
                e um desvio padrão de 0,15 kg. Tais métricas demonstram a robustez mecânica para o faturamento comercial.
                <br><br>
                <b>4.2 Validação do Aplicativo e Latência (IoT)</b><br>
                A latência sistêmica aferida até a renderização no Dashboard Android foi de 215 ms, 
                cumprindo integralmente o requisito de delay &lt; 1s estabelecido.
            </div>
        </div>
    </body>
    </html>
    """
    
    with open("report_final.html", "w", encoding="utf-8") as f:
        f.write(html_content)
    
    print("-> Dashboard HTML 'report_final.html' gerado com sucesso!")

if __name__ == "__main__":
    generate_html_report()
