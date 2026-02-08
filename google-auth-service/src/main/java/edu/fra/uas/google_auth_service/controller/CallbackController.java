package edu.fra.uas.google_auth_service.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CallbackController {

    /**
     * Step 1.5: Callback endpoint for Google OAuth redirect.
     * Displays the authorization code to the user for manual copy-pasting into the CLI.
     * Mapped to root /callback to match Google Console configuration.
     */
    @GetMapping("/callback")
    public ResponseEntity<String> callback(@RequestParam(name = "code", required = false) String code,
                                           @RequestParam(name = "error", required = false) String error) {
        if (error != null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_HTML).body("<html><body><h1>Login Failed</h1><p>Error: " + error + "</p></body></html>");
        }
        if (code == null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_HTML).body("<html><body><h1>Invalid Request</h1><p>No code received.</p></body></html>");
        }

        String html = """
            <html>
            <head>
                <title>... Login Successful</title>
                <style>
                    body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; text-align: center; padding: 50px; background-color: #f4f4f9; color: #333; }
                    .container { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 10px 25px rgba(0,0,0,0.1); max-width: 600px; margin: auto; }
                    h2 { color: #2c3e50; margin-bottom: 10px; }
                    p { color: #666; margin-bottom: 20px; }
                    .code-box { background: #f8f9fa; padding: 15px; border-radius: 6px; word-break: break-all; font-family: 'Consolas', 'Monaco', monospace; font-size: 14px; margin: 20px 0; border: 1px solid #e9ecef; color: #d63384; }
                    .copy-btn { background: #3498db; color: white; border: none; padding: 12px 24px; border-radius: 6px; cursor: pointer; font-size: 16px; transition: background 0.3s; }
                    .copy-btn:hover { background: #2980b9; }
                    .footer { margin-top: 30px; font-size: 12px; color: #aaa; }
                </style>
            </head>
            <body>
                <div class="container">
                    <h2>✅ Login Successful!</h2>
                    <p>You have successfully authenticated with Google.</p>
                    <p>Please copy the authorization code below and paste it into your WebX CLI terminal to complete the login process.</p>
                    
                    <div class="code-box" id="authCode">""" + code + """
                    </div>
                    
                    <button class="copy-btn" onclick="copyCode()">Copy Code to Clipboard</button>
                    
                    <div class="footer">WebX University Management System</div>
                </div>
                <script>
                    function copyCode() {
                        var codeText = document.getElementById("authCode").innerText;
                        navigator.clipboard.writeText(codeText).then(function() {
                            var btn = document.querySelector(".copy-btn");
                            btn.innerText = "Copied!";
                            btn.style.background = "#27ae60";
                            setTimeout(function() {
                                btn.innerText = "Copy Code to Clipboard";
                                btn.style.background = "#3498db";
                            }, 2000);
                        }, function(err) {
                            alert("Failed to copy code manually. Please select the text and copy it.");
                        });
                    }
                </script>
            </body>
            </html>
            """;

        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(html);
    }
}