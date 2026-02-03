package com.example.andkotfgb
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.andkotfgb.adapter.AdminUserAdapter
import com.example.andkotfgb.database.DatabaseHelper
import com.example.andkotfgb.model.Deposit
import com.example.andkotfgb.model.User
import java.io.File
import java.io.FileOutputStream
import java.util.*

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: AdminUserAdapter
    private lateinit var userList: List<User>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        val spMonth = findViewById<Spinner>(R.id.spMonth)
        val spYear = findViewById<Spinner>(R.id.spYear)
        recycler = findViewById(R.id.recyclerMembers)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnPdf = findViewById<Button>(R.id.btnPdf)

        db = DatabaseHelper(this)

        // 🔹 Month spinner
        val months = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        spMonth.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, months)

        // 🔹 Year spinner
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (currentYear - 5..currentYear + 5).toList()
        spYear.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, years)

        // 🔹 Load all users
        userList = db.getAllUsers()
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = AdminUserAdapter(userList)
        recycler.adapter = adapter

        // 🔹 Save button: store deposits into SQLite
        btnSave.setOnClickListener {
            val monthIndex = spMonth.selectedItemPosition + 1
            val year = spYear.selectedItem as Int

            for (user in userList) {
                val data = adapter.depositData[user.id]
                val amount = data?.first ?: 0.0
                val status = data?.second ?: "Unpaid"

                db.insertDeposit(user.id, monthIndex, year, amount, status)
            }

            Toast.makeText(this, "Deposits saved for $monthIndex/$year", Toast.LENGTH_SHORT).show()
        }

        // 🔹 PDF button
        btnPdf.setOnClickListener {
            generatePdf()
        }
    }

    // 🔹 Generate Monthly PDF
    private fun generatePdf() {
        val pdf = PdfDocument()
        val paint = Paint()
        paint.textSize = 10f

        val pageInfo = PdfDocument.PageInfo.Builder(500, 700, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        var y = 30
        canvas.drawText("Monthly Deposit Report", 10f, y.toFloat(), paint)
        y += 25

        val monthIndex = findViewById<Spinner>(R.id.spMonth).selectedItemPosition + 1
        val year = findViewById<Spinner>(R.id.spYear).selectedItem as Int
        canvas.drawText("Month/Year: $monthIndex/$year", 10f, y.toFloat(), paint)
        y += 25

        val deposits: List<Deposit> = db.getDepositsByMonthYear(monthIndex, year)

        deposits.forEach { d ->
            val user = db.getUserById(d.userId)
            canvas.drawText(
                "${user?.name} | ${d.amount} | ${d.status}",
                10f,
                y.toFloat(),
                paint
            )
            y += 20
        }

        pdf.finishPage(page)

        val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloads, "monthly_deposit_report.pdf")
        pdf.writeTo(FileOutputStream(file))
        pdf.close()

        Toast.makeText(this, "PDF saved:\n${file.absolutePath}", Toast.LENGTH_LONG).show()
    }
}