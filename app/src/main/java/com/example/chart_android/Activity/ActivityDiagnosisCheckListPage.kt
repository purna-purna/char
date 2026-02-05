package com.example.chart_android.Activity

import android.app.ProgressDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chart_android.Models.Model_GetDiagnosisParameter
import com.example.chart_android.Models.Model_GetDiagnosisParameter.FormDdata
import com.example.chart_android.R
import com.example.chart_android.RestApi.ApiClient
import com.example.chart_android.RestApi.ApiInterface
import com.example.chart_android.Utils.Constant
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ActivityDiagnosisCheckListPage : AppCompatActivity() {

    lateinit var lDiagnosisItemsList: LinearLayout
    lateinit var btnProceed: Button
    private val formFields = ArrayList<Model_GetDiagnosisParameter.FormMasterData>()
    val selectedFields = ArrayList<FormDdata>();


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diagnosis_list)
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar!!.setDisplayHomeAsUpEnabled(true);
        supportActionBar!!.setDisplayShowHomeEnabled(true);
        supportActionBar!!.title = ""
        lDiagnosisItemsList = findViewById(R.id.l_diagnosis_items)
        findViewById<TextView>(R.id.tvTitle).text = intent.extras!!.getString("diagnosis_name", "");
        PatientChildDiagnosisView(intent.extras!!.getString("diagnosis_id", ""))
        btnProceed = findViewById(R.id.btnProceed)
        changeBtnProceedVisibility()

//        findViewById<CheckBox>(R.id.cbSelectAll).setOnCheckedChangeListener { buttonView, isChecked ->
//            formFields.map { it.selected = isChecked }
//            recyclerView.adapter?.notifyDataSetChanged()
//        }
//
        btnProceed.setOnClickListener {
            Constant.form_Title.addAll(selectedFields)
            finish()
        }

    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }


    private fun PatientChildDiagnosisView(id: String) {
        val pDialog = ProgressDialog(this@ActivityDiagnosisCheckListPage)
        pDialog.show()
        pDialog.setCancelable(false)
        pDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        pDialog.setContentView(R.layout.progressdialog)
        val client = ApiClient.getClient().create(ApiInterface::class.java)
        val request: Call<Model_GetDiagnosisParameter> = client.GetDiagnosisParameter(id)
        request.enqueue(object : Callback<Model_GetDiagnosisParameter> {
            override fun onResponse(
                call: Call<Model_GetDiagnosisParameter>,
                response: Response<Model_GetDiagnosisParameter>
            ) {
                if (response.isSuccessful) {
                    val status = response.body()!!.getStatus()
                    if (status == 200) {
                        pDialog.dismiss()
                        val formData = response.body()!!.getform_master_data()
                        prepareList(formData)
                    } else if (status == 400) {
                        pDialog.dismiss()
                        Toast.makeText(
                            this@ActivityDiagnosisCheckListPage,
                            "Unable to process your request",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (status == 401) {
                        pDialog.dismiss()
                        Toast.makeText(
                            this@ActivityDiagnosisCheckListPage,
                            "Unable to process your request",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (status == 500) {
                        pDialog.dismiss()
                        Toast.makeText(
                            this@ActivityDiagnosisCheckListPage,
                            "Internal Server",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    pDialog.dismiss()
                }
            }

            override fun onFailure(call: Call<Model_GetDiagnosisParameter>, t: Throwable) {
                pDialog.dismiss()
                Toast.makeText(this@ActivityDiagnosisCheckListPage, t.message, Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun prepareList(formData: ArrayList<Model_GetDiagnosisParameter.FormMasterData>) {
        lDiagnosisItemsList.removeAllViews()
        for(item in formData) {
            val inflater = LayoutInflater.from(this@ActivityDiagnosisCheckListPage)
            val titleTile = inflater.inflate(R.layout.adapter_diagnosis_check_list_title_tile, null)
            val textView = titleTile.findViewById<TextView>(R.id.tv_Title)
            textView.text = item.TITLE
            if(item.form_data.size > 1) {
                lDiagnosisItemsList.addView(titleTile)
            }
            for(childItem in item.form_data) {
                val itemTile = inflater.inflate(R.layout.adapter_diagnosis_check_list_tile, null)
                val textView = itemTile.findViewById<TextView>(R.id.tv_Title)
                val btnRadio = itemTile.findViewById<RadioButton>(R.id.btnRadio)
                val checkbox = itemTile.findViewById<CheckBox>(R.id.checkbox)
                btnRadio.isChecked = selectedFields.contains(childItem)
                checkbox.isChecked = selectedFields.contains(childItem)
                if(item.FORM_TYPE == "single_selection") {
                    btnRadio.visibility = View.VISIBLE
                    checkbox.visibility = View.GONE
                } else {
                    btnRadio.visibility = View.GONE
                    checkbox.visibility = View.VISIBLE
                }

                btnRadio.setOnClickListener {
                    selectedFields.removeAll(item.form_data.toSet())
                    selectedFields.add(childItem)
                    changeBtnProceedVisibility()
                    prepareList(formData)
                }

                checkbox.setOnCheckedChangeListener { _, isChecked ->
                    if(isChecked) {
                        selectedFields.add(childItem)
                    } else {
                        selectedFields.remove(childItem)
                    }
                    changeBtnProceedVisibility()
                }

                textView.text = childItem.title
                lDiagnosisItemsList.addView(itemTile)
            }
        }
    }

    fun changeBtnProceedVisibility() {
        if(selectedFields.isNotEmpty()) {
            btnProceed.visibility = View.VISIBLE
        } else {
            btnProceed.visibility = View.GONE
        }
    }
}

class CheckListAdapter(
    private val context: Context,
    private val formDdata: java.util.ArrayList<FormDdata>,
    private val btnProceed: Button
) : RecyclerView.Adapter<CheckListAdapter.MyViewHolder>() {
    private var arrayListField: java.util.ArrayList<FormDdata.Fields>? = null
    private var strFormId: String? = null
    private var vitalZKey: String? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        btnProceed.visibility = View.GONE
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_diagnosis_check_list_tile, parent, false)
        return MyViewHolder(v)
    }

    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {
        arrayListField = formDdata[position].fields
        strFormId = formDdata[0].forM_ID.toString()
        if (formDdata[0].vitalZ_WEB_SERVICE != null) {
            vitalZKey = formDdata[0].vitalZ_WEB_SERVICE
        }
        holder.tvTitle.text = "" + formDdata[position].title
        holder.ivCheck.isChecked = formDdata[position].selected
        holder.ivCheck.setOnCheckedChangeListener(null)
        holder.ivCheck.setOnCheckedChangeListener { _, isChecked ->
            formDdata[position].selected = isChecked
            (context as AppCompatActivity).runOnUiThread {
                if (formDdata.filter { s -> s.selected }.isNotEmpty()) {
                    btnProceed.visibility = View.VISIBLE
                } else {
                    btnProceed.visibility = View.GONE
                }
            }
        }

    }

    override fun getItemCount(): Int {
        return formDdata.size
    }

    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView
        val ivCheck: CheckBox

        init {
            tvTitle = itemView.findViewById(R.id.tv_Title)
            ivCheck = itemView.findViewById(R.id.image_circle)
        }
    }

}
