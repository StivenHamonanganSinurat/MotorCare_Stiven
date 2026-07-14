package com.motorcare.app.ui.settings

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.motorcare.app.data.backup.ImportMode
import com.motorcare.app.databinding.FragmentSettingsBinding
import com.motorcare.app.util.collectFlow
import com.motorcare.app.util.DateUtils.toDateTime
import com.motorcare.app.util.Constants
import com.motorcare.app.util.showToast
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupPreferencesListeners()
        setupEventCollector()
        setupBackupActions()
    }

    private fun setupPreferencesListeners() {
        // Theme switch
        collectFlow(viewModel.isDarkTheme) { isDark ->
            binding.switchDarkTheme.isChecked = isDark
        }
        binding.switchDarkTheme.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setDarkTheme(isChecked)
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Auto backup switch
        collectFlow(viewModel.isAutoBackupEnabled) { isEnabled ->
            binding.switchAutoBackup.isChecked = isEnabled
        }
        binding.switchAutoBackup.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setAutoBackupEnabled(isChecked)
        }

        // Notifications switch
        collectFlow(viewModel.isServiceNotifEnabled) { isEnabled ->
            binding.switchNotifService.isChecked = isEnabled
        }
        binding.switchNotifService.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setServiceNotifEnabled(isChecked)
        }

        collectFlow(viewModel.isTaxNotifEnabled) { isEnabled ->
            binding.switchNotifTax.isChecked = isEnabled
        }
        binding.switchNotifTax.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setTaxNotifEnabled(isChecked)
        }

        // Last backup text representation
        collectFlow(viewModel.lastBackupDate) { timestamp ->
            if (timestamp > 0) {
                binding.tvLastBackup.text = "Terakhir backup: ${timestamp.toDateTime()}"
            } else {
                binding.tvLastBackup.text = "Terakhir backup: Belum pernah"
            }
        }
    }

    private fun setupBackupActions() {
        binding.btnExport.setOnClickListener {
            viewModel.exportBackup()
        }

        binding.btnImport.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            startActivityForResult(intent, Constants.REQUEST_BACKUP_FILE)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constants.REQUEST_BACKUP_FILE && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                showImportModeSelectionDialog(uri)
            }
        }
    }

    private fun showImportModeSelectionDialog(uri: Uri) {
        viewModel.previewBackup(uri) { result ->
            if (result.isSuccess) {
                val metadata = result.getOrNull()!!
                val message = """
                    File valid!
                    
                    Detail cadangan:
                    • Tanggal: ${metadata.backupDate.toDateTime()}
                    • Versi App: ${metadata.version}
                    • Jumlah Motor: ${metadata.totalMotors}
                    • Jumlah Servis: ${metadata.totalServices}
                    • Catatan BBM: ${metadata.totalFuelRecords}
                    
                    Pilih opsi pemulihan data:
                """.trimIndent()

                AlertDialog.Builder(requireContext())
                    .setTitle("Konfirmasi Pemulihan")
                    .setMessage(message)
                    .setPositiveButton("Tambah ke Data Existing") { _, _ ->
                        viewModel.importBackup(uri, ImportMode.APPEND)
                    }
                    .setNeutralButton("Ganti Semua Data") { _, _ ->
                        viewModel.importBackup(uri, ImportMode.REPLACE)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            } else {
                requireContext().showToast("File tidak valid atau rusak!")
            }
        }
    }

    private fun setupEventCollector() {
        collectFlow(viewModel.events) { event ->
            when (event) {
                is SettingsEvent.BackupSuccess -> requireContext().showToast("Backup berhasil: ${event.fileName}")
                is SettingsEvent.BackupError -> requireContext().showToast("Backup gagal: ${event.message}")
                is SettingsEvent.ImportSuccess -> requireContext().showToast("Restore berhasil! ${event.motorCount} Motor dimuat.")
                is SettingsEvent.ImportError -> requireContext().showToast("Restore gagal: ${event.message}")
                is SettingsEvent.ImportProgress -> requireContext().showToast("Sedang memproses pemulihan...")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
