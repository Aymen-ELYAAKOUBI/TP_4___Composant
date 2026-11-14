package com.example.tp_4___composant

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class Exo2NetworkFragment : Fragment() {

    private lateinit var btnDownload: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvNetworkResult: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_exo2_network, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnDownload = view.findViewById(R.id.btnDownload)
        progressBar = view.findViewById(R.id.progressBar)
        tvNetworkResult = view.findViewById(R.id.tvNetworkResult)

        btnDownload.setOnClickListener {
            handleDownloadData()
        }
    }

    /**
     * Checks if the device has an active Internet connection using ConnectivityManager.
     */
    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val activeNetwork = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            @Suppress("DEPRECATION")
            return networkInfo != null && networkInfo.isConnected
        }
    }

    private fun handleDownloadData() {
        if (!isNetworkAvailable()) {
            tvNetworkResult.text = """
                ⚠️ Connectivité Réseau :
                Statut : Non connecté à Internet.
                Erreur : Veuillez activer le Wi-Fi ou les données mobiles et réespérer.
            """.trimIndent()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnDownload.isEnabled = false
        tvNetworkResult.text = "Connexion au serveur et téléchargement des données..."

        // Perform HTTP Request on Dispatchers.IO
        lifecycleScope.launch(Dispatchers.IO) {
            val result = fetchApiData("https://jsonplaceholder.typicode.com/todos/1")

            withContext(Dispatchers.Main) {
                progressBar.visibility = View.GONE
                btnDownload.isEnabled = true
                tvNetworkResult.text = result
            }
        }
    }

    /**
     * Performs a HTTP GET request using HttpURLConnection.
     */
    private fun fetchApiData(urlString: String): String {
        var urlConnection: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            urlConnection = url.openConnection() as HttpURLConnection
            urlConnection.requestMethod = "GET"
            urlConnection.connectTimeout = 10000
            urlConnection.readTimeout = 10000
            urlConnection.setRequestProperty("Accept", "application/json")

            val responseCode = urlConnection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val inputStream = urlConnection.inputStream
                val reader = BufferedReader(InputStreamReader(inputStream))
                val stringBuilder = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    stringBuilder.append(line).append("\n")
                }
                reader.close()

                """
                ✅ Connexion Réseau Réussie !
                Code HTTP : $responseCode (OK)
                
                Données JSON téléchargées depuis l'API :
                ${stringBuilder.toString()}
                """.trimIndent()
            } else {
                "❌ Erreur HTTP : Code de réponse du serveur = $responseCode"
            }
        } catch (e: Exception) {
            """
            ❌ Exception lors de la connexion réseau :
            Type d'erreur : ${e.javaClass.simpleName}
            Message : ${e.localizedMessage ?: "Erreur inconnue de connexion"}
            """.trimIndent()
        } finally {
            urlConnection?.disconnect()
        }
    }
}
