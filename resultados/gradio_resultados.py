import gradio as gr
import pandas as pd
import os
import time

def load_data():
    df = pd.DataFrame({
        "Métrica": ["Erro de Medição", "Desvio Padrão", "Latência", "CAPEX"],
        "Valor Obtido": ["0.8%", "± 0.15 kg", "215 ms", "R$ 145,50"],
        "Status": ["✅ ATENDIDO", "✅ ATENDIDO", "✅ ATENDIDO", "✅ ATENDIDO"]
    })
    
    texto = """
    Os resultados experimentais demonstram que o protótipo atinge erro de medição de 0,8%, 
    latência sistêmica de 215 ms e custo de implementação de R$ 145,50.
    """
    
    img1 = "grafico_precisao_metrologica.png" if os.path.exists("grafico_precisao_metrologica.png") else None
    img2 = "grafico_capex.png" if os.path.exists("grafico_capex.png") else None
    
    return df, texto, img1, img2

with gr.Blocks(title="Disposal Queen - Resultados") as demo:
    gr.Markdown("# ⚖️ Resultados da Dissertação - Disposal Queen")
    
    with gr.Row():
        df, txt, i1, i2 = load_data()
        gr.DataFrame(df, label="Validação Técnica")
        
    with gr.Row():
        if i1: gr.Image(i1, label="Precisão Metrológica")
        if i2: gr.Image(i2, label="Viabilidade Financeira")
        
    gr.Markdown("## 📝 Texto para Dissertação")
    gr.Textbox(txt, label="Capítulo 4 - Resultados", lines=5)

if __name__ == "__main__":
    print("Iniciando Servidor Gradio em http://0.0.0.0:7860")
    demo.launch(server_name="0.0.0.0", server_port=7860, inline=False, quiet=False)
