package com.cloudforge.imcv2;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;           // Import essencial para View.VISIBLE
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import com.cloudforge.imcv2.databinding.ActivityMainBinding;
import com.cloudforge.imcv2.viewmodel.IMCViewModel;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private IMCViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new IMCViewModel();

        setupSpinners();

        // Botão calcular
        binding.btnCalcular.setOnClickListener(v -> calcularTudo());

        // Botões GitHub e Instagram
        binding.btnGitHub.setOnClickListener(v -> abrirLink("https://github.com/devcarlosmiguel/"));
        binding.btnInstagram.setOnClickListener(v -> abrirLink("https://www.instagram.com/c.miguelk/"));
    }

    // Função para abrir links externos
    private void abrirLink(String url) {
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setData(Uri.parse(url));
        startActivity(i);
    }

    // Configura os Spinners
    private void setupSpinners() {
        String[] atividades = {"Sedentário", "Leve", "Moderado", "Intenso", "Muito intenso"};
        ArrayAdapter<String> adapterAtividade = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, atividades);
        binding.spinnerAtividade.setAdapter(adapterAtividade);

        String[] objetivos = {"Saudável", "Manutenção", "Hipertrofia", "Cutting"};
        ArrayAdapter<String> adapterObjetivo = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, objetivos);
        binding.spinnerObjetivo.setAdapter(adapterObjetivo);
    }

    // Calcula IMC, água, calorias e proteínas
    private void calcularTudo() {
        try {
            if (binding.editPeso.getText().toString().isEmpty() ||
                    binding.editAltura.getText().toString().isEmpty() ||
                    binding.editIdade.getText().toString().isEmpty()) {
                binding.editPeso.setError("Preencha todos os campos");
                return;
            }

            double peso = Double.parseDouble(binding.editPeso.getText().toString());
            double altura = Double.parseDouble(binding.editAltura.getText().toString());
            int idade = Integer.parseInt(binding.editIdade.getText().toString());
            double alturaCm = altura * 100;
            String sexo = binding.radioMasculino.isChecked() ? "M" : "F";

            // --- IMC e Água ---
            double imc = viewModel.calcularIMC(peso, altura);
            double agua = viewModel.calcularAgua(peso);
            String categoria = viewModel.getCategoria(imc);

            // --- Proteínas e calorias ---
            int proteinaSaudavel = viewModel.proteinaSaudavel(peso);
            int proteinaHipertrofia = viewModel.proteinaHipertrofia(peso);
            int caloriasSedentario = viewModel.caloriasSedentario(peso, alturaCm, idade, sexo);

            // --- Atualiza UI ---
            binding.cardResultado.setVisibility(View.VISIBLE);
            binding.txtImc.setText(String.format("IMC: %.2f (%s)", imc, categoria));
            binding.txtAgua.setText(String.format("Água diária: %.2f L", agua));
            binding.txtCalorias.setText("Calorias (sedentário): " + caloriasSedentario + " kcal");
            binding.txtProteina.setText(
                    "Proteína saudável: " + proteinaSaudavel + " g\n" +
                            "Proteína hipertrofia: " + proteinaHipertrofia + " g"
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Retorna fator de atividade de acordo com o Spinner
    private double getFatorAtividade(int pos) {
        switch (pos) {
            case 0: return 1.2;   // Sedentário
            case 1: return 1.375; // Leve
            case 2: return 1.55;  // Moderado
            case 3: return 1.725; // Intenso
            case 4: return 1.9;   // Muito intenso
            default: return 1.2;
        }
    }
}
