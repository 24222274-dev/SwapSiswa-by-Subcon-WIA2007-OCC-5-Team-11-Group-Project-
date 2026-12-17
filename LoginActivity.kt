package com.um.swapsiswa.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.um.swapsiswa.R
import com.um.swapsiswa.databinding.ActivityLoginBinding
import com.um.swapsiswa.viewmodel.MainViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: MainViewModel by viewModels()

    private val faculties = listOf(
        "Faculty of Computer Science & Information Technology (FSKTM)",
        "Faculty of Engineering",
        "Faculty of Science",
        "Faculty of Arts & Social Sciences",
        "Faculty of Business & Economics",
        "Faculty of Medicine",
        "Faculty of Law",
        "Academy of Islamic Studies",
        "Faculty of Built Environment",
        "Faculty of Dentistry",
        "Faculty of Education",
        "Faculty of Languages & Linguistics",
        "Academy of Malaysian Studies"
    )

    private val colleges = listOf(
        "KK1 (Kolej Tunku Abdul Rahman)",
        "KK2 (Kolej Tuanku Bahiyah)",
        "KK3 (Kolej Chancellor)",
        "KK4 (Kolej Tun Dr. Ismail)",
        "KK5 (Kolej Perdana)",
        "KK6 (Kolej 6)",
        "KK7 (Kolej Za'ba)",
        "KK8 (Kolej Kediaman 8)",
        "KK9 (Kolej Kediaman 9)",
        "KK10 (Kolej Kediaman 10)",
        "KK11 (Kolej Ungku Abdul Aziz)",
        "KK12 (Kolej Kediaman Raja Dr. Nazrin Shah)",
        "KK13 (Kolej 13)",
        "Others / Off-Campus (e.g. Pantai, Bangsar South)"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()
        setupModeSwitcher()
        setupActions()
    }

    private fun setupSpinners() {
        val facultyAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, faculties)
        facultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFaculty.adapter = facultyAdapter

        val collegeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, colleges)
        collegeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCollege.adapter = collegeAdapter
    }

    private fun setupModeSwitcher() {
        binding.btnTabSignup.setOnClickListener {
            binding.layoutSignupGroup.visibility = View.VISIBLE
            binding.layoutLoginGroup.visibility = View.GONE

            binding.btnTabSignup.setBackgroundColor(getColor(R.color.navy_primary))
            binding.btnTabSignup.setTextColor(getColor(R.color.white))
            binding.btnTabLogin.setBackgroundColor(getColor(android.R.color.transparent))
            binding.btnTabLogin.setTextColor(getColor(R.color.slate_700))
        }

        binding.btnTabLogin.setOnClickListener {
            binding.layoutSignupGroup.visibility = View.GONE
            binding.layoutLoginGroup.visibility = View.VISIBLE

            binding.btnTabLogin.setBackgroundColor(getColor(R.color.navy_primary))
            binding.btnTabLogin.setTextColor(getColor(R.color.white))
            binding.btnTabSignup.setBackgroundColor(getColor(android.R.color.transparent))
            binding.btnTabSignup.setTextColor(getColor(R.color.slate_700))
        }
    }

    private fun setupActions() {
        // Sign Up Submit
        binding.btnSignupSubmit.setOnClickListener {
            try {
                val firstName = binding.etSignupFirstName.text.toString().trim()
                val lastName = binding.etSignupLastName.text.toString().trim()
                val matricNo = binding.etSignupMatricNo.text.toString().trim()
                val faculty = faculties[binding.spinnerFaculty.selectedItemPosition]
                val college = colleges[binding.spinnerCollege.selectedItemPosition]
                val password = binding.etSignupPassword.text.toString()
                val confirmPassword = binding.etSignupConfirmPassword.text.toString()

                if (firstName.isEmpty() || lastName.isEmpty() || matricNo.isEmpty() || password.isEmpty()) {
                    Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (password.length < 8) {
                    Toast.makeText(this, "Password must be at least 8 characters long", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                if (password != confirmPassword) {
                    Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                val email = "${matricNo.lowercase()}@siswa.um.edu.my"

                // Attempt register
                val registeredUser = viewModel.registerUser(
                    firstName = firstName,
                    lastName = lastName,
                    matricNo = matricNo,
                    password = password,
                    email = email,
                    faculty = faculty,
                    college = college
                )

                if (registeredUser == null) {
                    Toast.makeText(this, "Matric number already registered. Please log in!", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                Toast.makeText(this, "Account Created! Welcome, $firstName $lastName.", Toast.LENGTH_SHORT).show()
                launchMain()
            } catch (e: Exception) {
                Toast.makeText(this, "Signup Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                e.printStackTrace()
            }
        }

        // Login Submit
        binding.btnLoginSubmit.setOnClickListener {
            try {
                val matricNo = binding.etLoginMatricNo.text.toString().trim()
                val password = binding.etLoginPassword.text.toString()

                if (matricNo.isEmpty() || password.isEmpty()) {
                    Toast.makeText(this, "Please enter your Matric No. and password", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val user = viewModel.loginUser(matricNo, password)
                if (user == null) {
                    Toast.makeText(this, "Invalid Matric No. or password, or account not found!", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                Toast.makeText(this, "Welcome back, ${user.firstName}!", Toast.LENGTH_SHORT).show()
                launchMain()
            } catch (e: Exception) {
                Toast.makeText(this, "Login Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                e.printStackTrace()
            }
        }
    }

    private fun launchMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}