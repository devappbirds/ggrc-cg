package com.grem.ggrc.component;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.grem.ggrc.R;
import com.grem.ggrc.utils.ProgressRequestBody;


import java.util.Locale;


public class LoadingDialog extends Dialog {

    public LoadingDialog(@NonNull Context context) {
        super(context);
    }

    private boolean showProgress = false;
    private TextView tvPercentage;
    private ProgressBar pbPercentage;

    private final ProgressRequestBody.UploadCallbacks uploadCallbacks = new ProgressRequestBody.UploadCallbacks() {
        @Override
        public void onProgressUpdate(int percentage) {

            tvPercentage.setText(String.format(Locale.getDefault(),"Uploading %d %%", percentage));
            pbPercentage.setProgress(percentage);

        }

        @Override
        public void onError() {

        }

        @Override
        public void onFinish() {

        }
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //binding = DialogLoadingBinding.inflate(getLayoutInflater());
        setContentView(R.layout.dialog_loading);
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        setCancelable(false);

        tvPercentage= findViewById(R.id.tvPercentage);
        pbPercentage  = findViewById(R.id.progress);

        Window window = getWindow();
        window.setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);



    }

    public boolean isShowProgress() {
        return showProgress;
    }

    public void setShowProgress(boolean showProgress) {
        this.showProgress = showProgress;
    }

    public ProgressRequestBody.UploadCallbacks getUploadCallbacks() {
        return uploadCallbacks;
    }

    @Override
    public void show() {
        super.show();
        //FrameLayout flLogo = findViewById(R.id.flLogo);
        //Animation animation = AnimationUtils.loadAnimation(getContext(), R.anim.rotate);
        //flLogo.startAnimation(animation);



        if (showProgress){
            tvPercentage.setText("Uploading 0%");
            pbPercentage.setProgress(0);
            tvPercentage.setVisibility(View.VISIBLE);
            pbPercentage.setVisibility(View.VISIBLE);
        }else {
            tvPercentage.setVisibility(View.GONE);
            pbPercentage.setVisibility(View.GONE);
        }
    }

    @Override
    public void dismiss() {
        //lmsLogo.clearAnimation();
        super.dismiss();
    }
}
