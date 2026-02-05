//package com.example.chart_android.Activity
//
//import android.app.ProgressDialog
//import android.graphics.Color
//import android.graphics.drawable.ColorDrawable
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.ViewGroup
//import android.widget.*
//import androidx.appcompat.app.AppCompatActivity
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.chart_android.Adapter.Adapter_Patient_Diagnosis_ChildForm
//import com.example.chart_android.Models.Model_GetDiagnosisParameter
//import com.example.chart_android.Models.Model_GetDiagnosisParameter.BasicData
//import com.example.chart_android.Models.Model_GetDiagnosisParameter.FormDdata
//import com.example.chart_android.R
//import com.example.chart_android.RestApi.ApiClient
//import com.example.chart_android.RestApi.ApiInterface
//import com.example.chart_android.Utils.Constant
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class ActivityDiagnosisExaminePage : AppCompatActivity() {
//
//    lateinit var recyclerView: RecyclerView
//    lateinit var btnProceed: Button
//    lateinit var exams: ArrayList<String>
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_diagnosis_examine)
//        setSupportActionBar(findViewById(R.id.toolbar))
//        supportActionBar!!.setDisplayHomeAsUpEnabled(true);
//        supportActionBar!!.setDisplayShowHomeEnabled(true);
//        supportActionBar!!.title = ""
//        recyclerView = findViewById(R.id.rcv_diagnosis_items)
//        recyclerView.layoutManager = LinearLayoutManager(this)
//        exams = intent.extras!!.getStringArrayList("diagnosis_exams") as ArrayList<String>
//        findViewById<TextView>(R.id.tvTitle).text = intent.extras!!.getString("diagnosis_name", "")
//        PatientChildDiagnosisView(intent.extras!!.getString("diagnosis_id", ""))
//        btnProceed = findViewById(R.id.btnProceed)
//    }
//
//
//    private fun PatientChildDiagnosisView(id: String) {
//        val pDialog = ProgressDialog(this@ActivityDiagnosisExaminePage)
//        pDialog.show()
//        pDialog.setCancelable(false)
//        pDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//        pDialog.setContentView(R.layout.progressdialog)
//        val client = ApiClient.getClient().create(ApiInterface::class.java)
//        val request: Call<Model_GetDiagnosisParameter> = client.GetDiagnosisParameter(id)
//        request.enqueue(object : Callback<Model_GetDiagnosisParameter> {
//            override fun onResponse(
//                call: Call<Model_GetDiagnosisParameter>,
//                response: Response<Model_GetDiagnosisParameter>
//            ) {
//                if (response.isSuccessful) {
//                    val status = response.body()!!.getStatus()
//                    if (status == 200) {
//                        pDialog.dismiss()
//                        val formData = response.body()!!.getForm_data()
//                        val ldata = ArrayList<FormDdata>()
//                        for (i in formData.indices) {
//                            ldata.add(formData.get(i))
//                        }
//                        // when add new test just remove constant value
//                        Constant.isEnableFetch = ""
//                        val adapter = CheckListAdapter(
//                            this@ActivityDiagnosisCheckListPage,
//                            response.body()!!.getBasic_data(), ldata,
//                            btnProceed
//                        )
//                        recyclerView.adapter = adapter
//                    } else if (status == 400) {
//                        pDialog.dismiss()
//                        Toast.makeText(
//                            this@ActivityDiagnosisCheckListPage,
//                            "Unable to process your request",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    } else if (status == 401) {
//                        pDialog.dismiss()
//                        Toast.makeText(
//                            this@ActivityDiagnosisCheckListPage,
//                            "Unable to process your request",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    } else if (status == 500) {
//                        pDialog.dismiss()
//                        Toast.makeText(
//                            this@ActivityDiagnosisCheckListPage,
//                            "Internal Server",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    }
//                } else {
//                    pDialog.dismiss()
//                }
//            }
//
//            override fun onFailure(call: Call<Model_GetDiagnosisParameter>, t: Throwable) {
//                pDialog.dismiss()
//                Toast.makeText(this@ActivityDiagnosisCheckListPage, t.message, Toast.LENGTH_SHORT).show()
//            }
//        })
//    }
//}
//
//class Adapter_Patient_DiagnosisForm(
//    private val context: Context,
//    private val basicData: BasicData,
//    private val formDdata: java.util.ArrayList<FormDdata>,
//    addPhotoView: AddPhotoView
//) : RecyclerView.Adapter<Adapter_Patient_DiagnosisForm.MyViewHolder>() {
//    private var arrayListField: java.util.ArrayList<FormDdata.Fields>? = null
//    private var strFormId: String? = null
//    private var vitalZKey: String? = null
//    private val addPhotoView: AddPhotoView
//    override fun onCreateViewHolder(
//        parent: ViewGroup,
//        viewType: Int
//    ): MyViewHolder {
//        val v = LayoutInflater.from(parent.context)
//            .inflate(R.layout.adapter_patient_child_diagnosis_title, parent, false)
//        return MyViewHolder(v)
//    }
//
//    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
//        arrayListField = formDdata[position].fields
//        strFormId = formDdata[0].forM_ID.toString()
//        if (formDdata[0].vitalZ_WEB_SERVICE != null) {
//            vitalZKey = formDdata[0].vitalZ_WEB_SERVICE
//        }
//        holder.txt_blood_heading.text = "" + formDdata[position].title
//        holder.recy_child_form.setHasFixedSize(true)
//        holder.recy_child_form.layoutManager = LinearLayoutManager(context)
//        val adapter = Adapter_Patient_Diagnosis_ChildForm(
//            context, arrayListField, basicData, strFormId, position,
//            Constant.diagnosis_subDivision_Name[position],
//            Constant.diagnosisTitle[position]
//        ) { imageView -> addPhotoView.onAddImageNew(imageView) }
//        holder.recy_child_form.adapter = adapter
//        adapter.notifyDataSetChanged()
//    }
//
//    override fun getItemCount(): Int {
//        return formDdata.size
//    }
//
//    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        private val txt_blood_heading: TextView
//        private val recy_child_form: RecyclerView
//        private val linear: LinearLayout
//
//        init {
//            txt_blood_heading = itemView.findViewById(R.id.txt_blood_heading)
//            recy_child_form = itemView.findViewById(R.id.recy_child_form)
//            linear = itemView.findViewById(R.id.linear)
//        }
//    }
//
//    interface AddPhotoView {
//        fun onAddImageNew(imageView: ImageView?)
//    }
//
//    init {
//        for (index in formDdata.indices) {
//            Constant.diagnosis_subDivision_Name.add(basicData.diagnosiS_SUB_DIVISION_NAME)
//            Constant.diagnosisTitle.add(basicData.name)
//        }
//        this.addPhotoView = addPhotoView
//    }
//}
