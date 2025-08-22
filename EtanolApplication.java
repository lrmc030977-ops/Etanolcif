package com.energeticasantahelena.etanolapp;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.energeticasantahelena.etanolapp.data.AppDatabase;
import com.energeticasantahelena.etanolapp.model.Base;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class EtanolApplication extends Application {
    private static final String TAG = "EtanolApplication";
    private static final String PREFS_NAME = "etanol_app_prefs";
    private static final String FIRST_RUN_KEY = "first_run";

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Verificar se é a primeira execução do aplicativo
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean isFirstRun = prefs.getBoolean(FIRST_RUN_KEY, true);
        
        if (isFirstRun) {
            // Carregar dados iniciais
            loadInitialData();
            
            // Marcar que não é mais a primeira execução
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean(FIRST_RUN_KEY, false);
            editor.apply();
        }
    }
    
    private void loadInitialData() {
        try {
            // Obter instância do banco de dados
            AppDatabase db = AppDatabase.getInstance(this);
            
            // Carregar dados do arquivo CSV
            InputStream is = getAssets().open("bases_fretes_distancias.csv");
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            
            // Pular o cabeçalho
            String line = reader.readLine();
            
            // Lista para armazenar as bases
            List<Base> bases = new ArrayList<>();
            
            // Ler cada linha do arquivo
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String nome = parts[0];
                    double frete = Double.parseDouble(parts[1]);
                    int distancia = Integer.parseInt(parts[2]);
                    
                    // Criar objeto Base
                    Base base = new Base(nome, frete, distancia);
                    bases.add(base);
                }
            }
            
            // Fechar o leitor
            reader.close();
            
            // Inserir bases no banco de dados
            db.baseDao().insertAll(bases.toArray(new Base[0]));
            
            Log.d(TAG, "Dados iniciais carregados com sucesso: " + bases.size() + " bases");
        } catch (IOException e) {
            Log.e(TAG, "Erro ao carregar dados iniciais", e);
        }
    }
}
