package com.example.chart_android.Adapter;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.chart_android.Fragment.Fragment_Diagnosis_History;
import com.example.chart_android.Models.Model_Patient_Enrolled_List_Details;
import com.example.chart_android.R;

import java.sql.Array;
import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class TestAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int ITEM = 0;
    private static final int LOADING = 1;

    private Context context;
    private ArrayList<Model_Patient_Enrolled_List_Details.Data> dataArraryList;

    private boolean isLoadingAdded = false;

    public TestAdapter(Context context) {
        this.context = context;
        dataArraryList = new ArrayList<>();
    }

    public ArrayList<Model_Patient_Enrolled_List_Details.Data> getMovies() {
        return dataArraryList;
    }

    public void setMovies(ArrayList<Model_Patient_Enrolled_List_Details.Data> movieResults) {
        this.dataArraryList = movieResults;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        switch (viewType) {
            case ITEM:
                viewHolder = getViewHolder(parent, inflater);
                break;
            case LOADING:
                View v2 = inflater.inflate(R.layout.item_progress, parent, false);
                viewHolder = new LoadingVH(v2);
                break;
        }
        return viewHolder;
    }

    @NonNull
    private RecyclerView.ViewHolder getViewHolder(ViewGroup parent, LayoutInflater inflater) {
        RecyclerView.ViewHolder viewHolder;
        View v1 = inflater.inflate(R.layout.adapter_patient_enrollment_list, parent, false);
        viewHolder = new MovieVH(v1);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {

        Model_Patient_Enrolled_List_Details.Data result = dataArraryList.get(position);

        switch (getItemViewType(position)) {
            case ITEM:
                final MovieVH movieVH = (MovieVH) holder;

                //movieVH.mMovieTitle.setText(result.Product_id);

                //movieVH.mMovieDesc.setText(result.Description);

                movieVH.txt_patient_name.setText("Name :");
                movieVH.txt_patient_address.setText("Address :");
                movieVH.txt_patient_mobileno.setText("Mobile Number :");
                movieVH.txt_patient_enroilldate.setText("Enrolled Date :");

                if (dataArraryList != null) {
                    movieVH.txt_name.setText("" + dataArraryList.get(position).getFIRST_NAME() + " " + dataArraryList.get(position).getLAST_NAME());
                    movieVH.txt_address.setText("" + dataArraryList.get(position).getADDRESS_1());
                    movieVH.txt_mobileno.setText("" + dataArraryList.get(position).getMOBILE());
                    movieVH.txt_enrolldate.setText("" + dataArraryList.get(position).getDOB());

                    if (dataArraryList.get(position).getPROFILE_IMAGE() != null) {
                        Glide.with(context)
                                .load(dataArraryList.get(position).getPROFILE_IMAGE())
                                .placeholder(R.drawable.healthe_app) //placeholder
                                .error(R.drawable.healthe_app) //error
                                .into(movieVH.img_enrll_user);
                    }

                    movieVH.img_user_click.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Log.i("Patient_Id :", String.valueOf(dataArraryList.get(position).getPATIENT_ID()));
                            FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                            FragmentTransaction ft = fm.beginTransaction();
                            Fragment_Diagnosis_History fragment = new Fragment_Diagnosis_History();
                            Bundle bundle = new Bundle();
                            bundle.putString("patient_id", String.valueOf(dataArraryList.get(position).getPATIENT_ID()));
                            fragment.setArguments(bundle);
                            ft.replace(R.id.contain, fragment).addToBackStack(null).commit();
                        }
                    });

                }
                break;

            case LOADING:
//                Do nothing
                break;
        }

    }

    @Override
    public int getItemCount() {
        return dataArraryList == null ? 0 : dataArraryList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return (position == dataArraryList.size() - 1 && isLoadingAdded) ? LOADING : ITEM;
    }

    /*
   Helpers
   _________________________________________________________________________________________________
    */

    public void add(Model_Patient_Enrolled_List_Details.Data r) {
        dataArraryList.add(r);
        notifyItemInserted(dataArraryList.size() - 1);
    }

    public void addAll(ArrayList<Model_Patient_Enrolled_List_Details.Data> moveResults) {
        for (Model_Patient_Enrolled_List_Details.Data result : moveResults) {
            add(result);
        }
    }

    public void remove(Model_Patient_Enrolled_List_Details.Data r) {
        int position = dataArraryList.indexOf(r);
        if (position > -1) {
            dataArraryList.remove(position);
            notifyItemRemoved(position);
        }
    }

    public void clear() {
        isLoadingAdded = false;
        while (getItemCount() > 0) {
            remove(getItem(0));
        }
    }

    public boolean isEmpty() {
        return getItemCount() == 0;
    }


    public void addLoadingFooter() {
        isLoadingAdded = true;
        add(new Model_Patient_Enrolled_List_Details.Data());
    }

    public void removeLoadingFooter() {
        isLoadingAdded = false;

        int position = dataArraryList.size() - 1;
        Model_Patient_Enrolled_List_Details.Data result = getItem(position);

        if (result != null) {
            dataArraryList.remove(position);
            notifyItemRemoved(position);
        }
    }

    public Model_Patient_Enrolled_List_Details.Data getItem(int position) {
        return dataArraryList.get(position);
    }


   /*
   View Holders
   _________________________________________________________________________________________________
    */

    /**
     * Main list's content ViewHolder
     */
    protected class MovieVH extends RecyclerView.ViewHolder {

        private TextView txt_patient_name, txt_name, txt_patient_address, txt_address, txt_patient_mobileno,
                txt_mobileno, txt_patient_enroilldate, txt_enrolldate;
        private CircleImageView img_enrll_user;
        private CardView card_view;
        private ImageView img_user_click;

        public MovieVH(View itemView) {
            super(itemView);
            txt_patient_name = itemView.findViewById(R.id.txt_patient_name);
            txt_name = itemView.findViewById(R.id.txt_name);
            txt_patient_address = itemView.findViewById(R.id.txt_patient_address);
            txt_address = itemView.findViewById(R.id.txt_address);
            txt_patient_mobileno = itemView.findViewById(R.id.txt_patient_mobileno);
            txt_mobileno = itemView.findViewById(R.id.txt_mobileno);
            txt_patient_enroilldate = itemView.findViewById(R.id.txt_patient_enroilldate);
            txt_enrolldate = itemView.findViewById(R.id.txt_enrolldate);

            img_enrll_user = itemView.findViewById(R.id.img_enrll_user);
            img_user_click = itemView.findViewById(R.id.img_user_click);
            card_view = itemView.findViewById(R.id.card_view);
        }
    }


    protected class LoadingVH extends RecyclerView.ViewHolder {

        public LoadingVH(View itemView) {
            super(itemView);
        }
    }


}
