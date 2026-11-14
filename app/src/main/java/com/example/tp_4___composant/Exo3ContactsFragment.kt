package com.example.tp_4___composant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Exo3ContactsFragment : Fragment() {

    private lateinit var btnLoadContacts: Button
    private lateinit var tvContactsStatus: TextView
    private lateinit var rvContacts: RecyclerView
    private lateinit var adapter: ContactAdapter

    private var pendingPhoneCallNumber: String? = null

    private val readContactsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            tvContactsStatus.text = "Permission READ_CONTACTS accordée. Chargement des contacts..."
            loadContactsFromDevice()
        } else {
            tvContactsStatus.text = "Erreur : Permission d\'accès aux contacts refusée."
            Toast.makeText(requireContext(), "Permission READ_CONTACTS refusée.", Toast.LENGTH_SHORT).show()
        }
    }

    private val callPhonePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val number = pendingPhoneCallNumber
        if (isGranted && !number.isNullOrEmpty()) {
            makeDirectPhoneCall(number)
        } else if (!number.isNullOrEmpty()) {
            // Fallback to dialer intent if CALL_PHONE permission is denied
            openPhoneDialer(number)
        }
        pendingPhoneCallNumber = null
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_exo3_contacts, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnLoadContacts = view.findViewById(R.id.btnLoadContacts)
        tvContactsStatus = view.findViewById(R.id.tvContactsStatus)
        rvContacts = view.findViewById(R.id.rvContacts)

        adapter = ContactAdapter(emptyList()) { contact ->
            initiateCall(contact.phoneNumber)
        }

        rvContacts.layoutManager = LinearLayoutManager(requireContext())
        rvContacts.adapter = adapter

        btnLoadContacts.setOnClickListener {
            checkAndLoadContacts()
        }

        checkAndLoadContacts()
    }

    private fun checkAndLoadContacts() {
        val permission = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.READ_CONTACTS
        )
        if (permission == PackageManager.PERMISSION_GRANTED) {
            loadContactsFromDevice()
        } else {
            readContactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    private fun loadContactsFromDevice() {
        val contactsList = mutableListOf<ContactItem>()

        try {
            val contentResolver = requireContext().contentResolver
            val cursor = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )

            cursor?.use {
                val idIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                while (it.moveToNext()) {
                    val id = if (idIndex >= 0) it.getString(idIndex) else ""
                    val name = if (nameIndex >= 0) it.getString(nameIndex) ?: "Inconnu" else "Inconnu"
                    val number = if (numberIndex >= 0) it.getString(numberIndex) ?: "" else ""

                    if (number.isNotEmpty()) {
                        contactsList.add(ContactItem(id, name, number))
                    }
                }
            }

            if (contactsList.isEmpty()) {
                tvContactsStatus.text = "Aucun contact trouvé dans le répertoire du téléphone."
            } else {
                tvContactsStatus.text = "Total : ${contactsList.size} contact(s) chargé(s) avec succès."
            }
            adapter.updateContacts(contactsList)

        } catch (e: Exception) {
            tvContactsStatus.text = "Erreur lors de la lecture des contacts : ${e.localizedMessage}"
        }
    }

    private fun initiateCall(phoneNumber: String) {
        val callPermission = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CALL_PHONE
        )

        if (callPermission == PackageManager.PERMISSION_GRANTED) {
            makeDirectPhoneCall(phoneNumber)
        } else {
            pendingPhoneCallNumber = phoneNumber
            callPhonePermissionLauncher.launch(Manifest.permission.CALL_PHONE)
        }
    }

    private fun makeDirectPhoneCall(phoneNumber: String) {
        try {
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:${phoneNumber.trim()}")
            }
            startActivity(intent)
        } catch (_: Exception) {
            // Fallback to ACTION_DIAL if ACTION_CALL fails (e.g. on emulator without phone capability)
            openPhoneDialer(phoneNumber)
        }
    }

    private fun openPhoneDialer(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:${phoneNumber.trim()}")
        }
        startActivity(intent)
    }
}
