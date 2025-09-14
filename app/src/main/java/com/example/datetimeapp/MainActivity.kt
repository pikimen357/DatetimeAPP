package com.example.datetimeapp

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.datetimeapp.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private val absensi = arrayOf(
        "Hadir Tepat Waktu",
        "Sakit",
        "Terlambat",
        "Izin"
    )

    private var selectedDate: Long = System.currentTimeMillis()
    private var selectedAbsen: String = absensi[0] // default

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        with(binding) {
            // adapter spinner
            val adapterAbsensi = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_item,
                absensi
            )
            adapterAbsensi.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerAbsen.adapter = adapterAbsensi

            // logika spinner
            spinnerAbsen.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        val selected = absensi[position]
                        selectedAbsen = selected

                        // masih ada toast kecil saat pilih absensi
//                        Toast.makeText(this@MainActivity, selected, Toast.LENGTH_SHORT).show()

                        // logika show/hide input keterangan
                        if (selected == "Sakit") {
                            etKeterangan.visibility = View.VISIBLE
                        } else {
                            etKeterangan.visibility = View.GONE
                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }

            // ambil tanggal dari calendarView
            calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
                val calendar = Calendar.getInstance()
                calendar.set(year, month, dayOfMonth)
                selectedDate = calendar.timeInMillis
            }

            // tombol submit
            btnSubmit.setOnClickListener {
                val hour: Int
                val minute: Int
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    hour = timePicker.hour
                    minute = timePicker.minute
                } else {
                    hour = timePicker.currentHour
                    minute = timePicker.currentMinute
                }

                val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
                val tanggalStr = sdf.format(Date(selectedDate))
                val jamStr = String.format("%02d:%02d", hour, minute)

                // jika sakit tapi keterangan kosong
                if (selectedAbsen == "Sakit" && etKeterangan.text.isNullOrBlank()) {
                    Toast.makeText(
                        this@MainActivity,
                        "Keterangan wajib diisi jika sakit!",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    val keteranganText = if (selectedAbsen == "Sakit")
                        " (${etKeterangan.text})" else ""

                    Toast.makeText(
                        this@MainActivity,
                        "Presensi berhasil: $selectedAbsen pada $tanggalStr jam $jamStr$keteranganText",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
