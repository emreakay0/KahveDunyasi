package com.example.kahvedunyasi.ui.main.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.repository.CartRepository
import com.example.kahvedunyasi.data.repository.UserRepository
import com.example.kahvedunyasi.ui.auth.AuthActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText

class ProfileFragment : Fragment() {

    private lateinit var avatarText: TextView
    private lateinit var usernameText: TextView
    private lateinit var emailText: TextView
    private lateinit var notificationSwitch: SwitchMaterial
    private lateinit var changePasswordButton: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_profile, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        avatarText = view.findViewById(R.id.avatarText)
        usernameText = view.findViewById(R.id.profileUsernameText)
        emailText = view.findViewById(R.id.profileEmailText)
        notificationSwitch = view.findViewById(R.id.notificationSwitch)
        changePasswordButton = view.findViewById(R.id.changePasswordButton)

        view.findViewById<MaterialButton>(R.id.editProfileButton).setOnClickListener { showEditProfileDialog() }
        changePasswordButton.setOnClickListener { showChangePasswordDialog() }
        view.findViewById<MaterialButton>(R.id.logoutButton).setOnClickListener { logout() }

        notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            UserRepository.setNotificationsEnabled(isChecked)
        }
    }

    override fun onResume() {
        super.onResume()
        bindProfile()
    }

    private fun bindProfile() {
        val user = UserRepository.getCurrentUser() ?: return
        avatarText.text = user.username.firstOrNull()?.uppercase() ?: "?"
        usernameText.text = user.username
        emailText.text = user.email
        notificationSwitch.isChecked = user.notificationsEnabled
        changePasswordButton.isEnabled = !user.isGuest
        changePasswordButton.alpha = if (user.isGuest) 0.5f else 1f
    }

    private fun showEditProfileDialog() {
        val user = UserRepository.getCurrentUser() ?: return
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_profile, null)
        val usernameInput = dialogView.findViewById<TextInputEditText>(R.id.editUsernameInput)
        val emailInput = dialogView.findViewById<TextInputEditText>(R.id.editEmailInput)
        usernameInput.setText(user.username)
        emailInput.setText(user.email)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.edit_profile))
            .setView(dialogView)
            .setPositiveButton("Kaydet") { _, _ ->
                val username = usernameInput.text?.toString().orEmpty().trim()
                val email = emailInput.text?.toString().orEmpty().trim()
                if (username.isBlank() || email.isBlank()) {
                    Toast.makeText(requireContext(), "Kullanici adi ve e-posta bos olamaz.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val result = UserRepository.updateProfile(username, email)
                Toast.makeText(requireContext(), result.message, Toast.LENGTH_SHORT).show()
                if (result.success) bindProfile()
            }
            .setNegativeButton("Iptal", null)
            .show()
    }

    private fun showChangePasswordDialog() {
        val user = UserRepository.getCurrentUser() ?: return
        if (user.isGuest) {
            Toast.makeText(requireContext(), "Misafir hesapta sifre degistirilemez.", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogView = layoutInflater.inflate(R.layout.dialog_change_password, null)
        val currentPasswordInput = dialogView.findViewById<TextInputEditText>(R.id.currentPasswordInput)
        val newPasswordInput = dialogView.findViewById<TextInputEditText>(R.id.newPasswordInput)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.change_password))
            .setView(dialogView)
            .setPositiveButton("Guncelle") { _, _ ->
                val newPassword = newPasswordInput.text?.toString().orEmpty()
                if (newPassword.isBlank()) {
                    Toast.makeText(requireContext(), "Yeni sifre bos olamaz.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val result = UserRepository.changePassword(
                    currentPasswordInput.text?.toString().orEmpty(),
                    newPassword
                )
                Toast.makeText(requireContext(), result.message, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Iptal", null)
            .show()
    }

    private fun logout() {
        CartRepository.clear()
        UserRepository.logout()
        startActivity(
            Intent(requireContext(), AuthActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
        )
        requireActivity().finish()
    }
}
