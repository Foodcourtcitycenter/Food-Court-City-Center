package com.foodcourtcitycentre.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import java.util.concurrent.TimeUnit;

public class AuthActivity extends Activity {
    private FirebaseAuth auth;
    private EditText emailField, passwordField, phoneField, codeField;
    private Button loginButton, signupButton, resetButton, sendCodeButton, verifyCodeButton, checkEmailButton;
    private String verificationId;
    private PhoneAuthProvider.ForceResendingToken resendToken;
    private final int red = 0xff8f2026;

    private TextView label(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(0xff282323);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private EditText field(String hint, int inputType) {
        EditText e = new EditText(this);
        e.setSingleLine(true); e.setHint(hint); e.setInputType(inputType);
        e.setPadding(24, 12, 24, 12);
        return e;
    }
    private Button button(String text) {
        Button b = new Button(this); b.setText(text); b.setAllCaps(false);
        return b;
    }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        auth = FirebaseAuth.getInstance();
        FirebaseUser current = auth.getCurrentUser();
        if (current != null && (current.getPhoneNumber() != null || current.isEmailVerified())) {
            openApp(); return;
        }
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xfffff8f1);
        LinearLayout page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(28, 34, 28, 28);
        scroll.addView(page);
        TextView brand = label("FOOD COURT", 27, true); brand.setTextColor(red); brand.setGravity(Gravity.CENTER);
        page.addView(brand);
        TextView sub = label("CITY CENTRE  •  KATHMANDU", 12, true); sub.setGravity(Gravity.CENTER);
        page.addView(sub);
        TextView title = label("Welcome", 25, true); title.setPadding(0, 28, 0, 4); page.addView(title);
        page.addView(label("Login with your email or mobile number.", 14, false));

        TextView emailTitle = label("EMAIL LOGIN", 13, true); emailTitle.setPadding(0, 24, 0, 4); page.addView(emailTitle);
        emailField = field("Email address", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        page.addView(emailField, fullWidth());
        passwordField = field("Password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        page.addView(passwordField, fullWidth());

        loginButton = button("Login with Email"); page.addView(loginButton, fullWidth());
        signupButton = button("Create New Account"); page.addView(signupButton, fullWidth());
        resetButton = button("Forgot Password?"); page.addView(resetButton, fullWidth());
        checkEmailButton = button("I've verified my email — Continue"); checkEmailButton.setVisibility(View.GONE); page.addView(checkEmailButton, fullWidth());

        TextView phoneTitle = label("MOBILE NUMBER LOGIN", 13, true); phoneTitle.setPadding(0, 25, 0, 4); page.addView(phoneTitle);
        phoneField = field("Mobile number, e.g. +9779768510414", InputType.TYPE_CLASS_PHONE);
        page.addView(phoneField, fullWidth());
        sendCodeButton = button("Send SMS OTP"); page.addView(sendCodeButton, fullWidth());
        codeField = field("Enter 6-digit SMS code", InputType.TYPE_CLASS_NUMBER);
        codeField.setVisibility(View.GONE); page.addView(codeField, fullWidth());
        verifyCodeButton = button("Verify OTP and Login"); verifyCodeButton.setVisibility(View.GONE); page.addView(verifyCodeButton, fullWidth());

        TextView note = label("Email accounts use an email verification/reset link. Mobile login uses an SMS OTP.", 12, false);
        note.setTextColor(0xff77716e); note.setPadding(0, 24, 0, 0); page.addView(note);

        loginButton.setOnClickListener(v -> loginEmail());
        signupButton.setOnClickListener(v -> createEmailAccount());
        resetButton.setOnClickListener(v -> resetPassword());
        checkEmailButton.setOnClickListener(v -> checkEmailVerified());
        sendCodeButton.setOnClickListener(v -> sendPhoneCode());
        verifyCodeButton.setOnClickListener(v -> verifyPhoneCode());
        setContentView(scroll);
    }

    private LinearLayout.LayoutParams fullWidth() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = 6; return p;
    }
    private String email() { return emailField.getText().toString().trim(); }
    private String password() { return passwordField.getText().toString(); }

    private void loginEmail() {
        if (email().isEmpty() || password().length() < 6) { toast("Enter a valid email and password (at least 6 characters)."); return; }
        loginButton.setEnabled(false);
        auth.signInWithEmailAndPassword(email(), password()).addOnCompleteListener(this, task -> {
            loginButton.setEnabled(true);
            if (!task.isSuccessful()) { toast(task.getException() == null ? "Login failed." : task.getException().getLocalizedMessage()); return; }
            FirebaseUser user = auth.getCurrentUser();
            if (user != null && user.isEmailVerified()) openApp();
            else {
                checkEmailButton.setVisibility(View.VISIBLE);
                if (user != null) user.sendEmailVerification();
                toast("Please verify your email using the link sent to your inbox, then tap Continue.");
            }
        });
    }

    private void createEmailAccount() {
        if (email().isEmpty() || password().length() < 6) { toast("Enter a valid email and a password with at least 6 characters."); return; }
        signupButton.setEnabled(false);
        auth.createUserWithEmailAndPassword(email(), password()).addOnCompleteListener(this, task -> {
            signupButton.setEnabled(true);
            if (!task.isSuccessful()) { toast(task.getException() == null ? "Account creation failed." : task.getException().getLocalizedMessage()); return; }
            FirebaseUser user = auth.getCurrentUser();
            if (user != null) user.sendEmailVerification().addOnCompleteListener(send -> {
                checkEmailButton.setVisibility(View.VISIBLE);
                toast(send.isSuccessful() ? "Verification link sent. Check your email inbox and spam folder." : "Account created, but email could not be sent. Try again.");
            });
        });
    }

    private void checkEmailVerified() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) { toast("Please login again."); return; }
        user.reload().addOnCompleteListener(this, task -> {
            FirebaseUser refreshed = auth.getCurrentUser();
            if (refreshed != null && refreshed.isEmailVerified()) openApp();
            else toast("Email is not verified yet. Open the verification link in your inbox first.");
        });
    }

    private void resetPassword() {
        if (email().isEmpty()) { toast("Enter your email address first."); return; }
        auth.sendPasswordResetEmail(email()).addOnCompleteListener(this, task ->
            toast(task.isSuccessful() ? "Password reset link sent to your email." :
                (task.getException() == null ? "Could not send reset email." : task.getException().getLocalizedMessage())));
    }

    private void sendPhoneCode() {
        String phone = phoneField.getText().toString().trim();
        if (!phone.startsWith("+") || phone.length() < 9) { toast("Enter mobile number with country code, e.g. +9779768510414."); return; }
        sendCodeButton.setEnabled(false);
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone).setTimeout(60L, TimeUnit.SECONDS).setActivity(this)
            .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                @Override public void onVerificationCompleted(PhoneAuthCredential credential) {
                    signInWithPhoneCredential(credential);
                }
                @Override public void onVerificationFailed(com.google.firebase.FirebaseException e) {
                    sendCodeButton.setEnabled(true);
                    toast(e.getLocalizedMessage() == null ? "Could not send SMS OTP." : e.getLocalizedMessage());
                }
                @Override public void onCodeSent(String id, PhoneAuthProvider.ForceResendingToken token) {
                    sendCodeButton.setEnabled(true); verificationId = id; resendToken = token;
                    codeField.setVisibility(View.VISIBLE); verifyCodeButton.setVisibility(View.VISIBLE);
                    toast("SMS OTP sent. Please check your phone.");
                }
            }).build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void verifyPhoneCode() {
        String code = codeField.getText().toString().trim();
        if (verificationId == null || code.length() != 6) { toast("Enter the 6-digit SMS code."); return; }
        signInWithPhoneCredential(PhoneAuthProvider.getCredential(verificationId, code));
    }
    private void signInWithPhoneCredential(PhoneAuthCredential credential) {
        auth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) openApp();
            else toast(task.getException() == null ? "OTP verification failed." : task.getException().getLocalizedMessage());
        });
    }
    private void openApp() {
        startActivity(new android.content.Intent(this, MainActivity.class));
        finish();
    }
}
