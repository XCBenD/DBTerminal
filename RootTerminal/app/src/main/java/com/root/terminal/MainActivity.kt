package com.root.terminal

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.ToggleButton
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {
    private lateinit var tvTerminalOutput: TextView
    private lateinit var etCommand: EditText
    private lateinit var btnExecute: Button
    private lateinit var btnClear: Button
    private lateinit var btnRunScript: Button
    private lateinit var btnThemeBlack: Button
    private lateinit var btnThemeWhite: Button
    private lateinit var btnThemeBlue: Button
    private lateinit var toggleRoot: ToggleButton
    private lateinit var scrollView: ScrollView
    private lateinit var mainLayout: android.widget.LinearLayout
    
    private val handler = Handler(Looper.getMainLooper())
    private val PICK_FILE_REQUEST = 1001
    
    // 主题颜色定义
    private val THEME_BLACK_BG = Color.parseColor("#000000")
    private val THEME_BLACK_TEXT = Color.parseColor("#00FF00")
    private val THEME_WHITE_BG = Color.parseColor("#FFFFFF")
    private val THEME_WHITE_TEXT = Color.parseColor("#000000")
    private val THEME_BLUE_BG = Color.parseColor("#001E3C")
    private val THEME_BLUE_TEXT = Color.parseColor("#00FFFF")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initViews()
        setupListeners()
        // 默认黑色主题
        applyTheme(THEME_BLACK_BG, THEME_BLACK_TEXT)
        
        appendOutput("Welcome to Root Terminal!\n")
        appendOutput("Device: ${android.os.Build.MODEL}\n")
        appendOutput("Android: ${android.os.Build.VERSION.RELEASE}\n\n")
        
        appendOutput("主题切换: 点击 [黑] [白] [蓝] 按钮切换背景\n\n")
        
        // Check root access on startup
        checkRootStatus()
    }

    private fun initViews() {
        tvTerminalOutput = findViewById(R.id.tvTerminalOutput)
        etCommand = findViewById(R.id.etCommand)
        btnExecute = findViewById(R.id.btnExecute)
        btnClear = findViewById(R.id.btnClear)
        btnRunScript = findViewById(R.id.btnRunScript)
        btnThemeBlack = findViewById(R.id.btnThemeBlack)
        btnThemeWhite = findViewById(R.id.btnThemeWhite)
        btnThemeBlue = findViewById(R.id.btnThemeBlue)
        toggleRoot = findViewById(R.id.toggleRoot)
        scrollView = findViewById(R.id.scrollView)
        mainLayout = findViewById(R.id.mainLayout)
    }

    private fun setupListeners() {
        btnExecute.setOnClickListener {
            val command = etCommand.text.toString().trim()
            if (command.isNotEmpty()) {
                executeCommand(command)
                etCommand.text.clear()
            }
        }
        
        btnClear.setOnClickListener {
            tvTerminalOutput.text = ""
        }
        
        btnRunScript.setOnClickListener {
            openFilePicker()
        }
        
        // 主题切换按钮
        btnThemeBlack.setOnClickListener {
            applyTheme(THEME_BLACK_BG, THEME_BLACK_TEXT)
            appendOutput("[Theme] 已切换到黑色主题\n")
        }
        
        btnThemeWhite.setOnClickListener {
            applyTheme(THEME_WHITE_BG, THEME_WHITE_TEXT)
            appendOutput("[Theme] 已切换到白色主题\n")
        }
        
        btnThemeBlue.setOnClickListener {
            applyTheme(THEME_BLUE_BG, THEME_BLUE_TEXT)
            appendOutput("[Theme] 已切换到蓝色主题\n")
        }
        
        toggleRoot.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                appendOutput("\n[+] Switching to ROOT mode...\n")
            } else {
                appendOutput("\n[+] Switching to NORMAL mode...\n")
            }
        }
        
        etCommand.setOnEditorActionListener { _, _, _ ->
            val command = etCommand.text.toString().trim()
            if (command.isNotEmpty()) {
                executeCommand(command)
                etCommand.text.clear()
            }
            true
        }
    }
    
    private fun applyTheme(bgColor: Int, textColor: Int) {
        mainLayout.setBackgroundColor(bgColor)
        scrollView.setBackgroundColor(bgColor)
        tvTerminalOutput.setBackgroundColor(bgColor)
        tvTerminalOutput.setTextColor(textColor)
    }

    private fun checkRootStatus() {
        Thread {
            val hasRoot = RootExecutor.checkRootAccess()
            handler.post {
                if (hasRoot) {
                    appendOutput("[✓] Root access available\n\n")
                } else {
                    appendOutput("[!] Root access NOT available\n")
                    appendOutput("[!] Some commands may fail without root\n\n")
                }
            }
        }.start()
    }

    private fun executeCommand(command: String) {
        val useRoot = toggleRoot.isChecked
        val prefix = if (useRoot) "root@android # " else "user@android $ "
        
        appendOutput("$prefix$command\n")
        
        Thread {
            val result = RootExecutor.executeCommand(command, useRoot)
            handler.post {
                if (result.output.isNotEmpty()) {
                    appendOutput(result.output)
                }
                if (result.error.isNotEmpty()) {
                    appendOutput("ERROR: ${result.error}")
                }
                if (result.exitCode != 0 && result.output.isEmpty() && result.error.isEmpty()) {
                    appendOutput("[Command exited with code: ${result.exitCode}]\n")
                }
                appendOutput("\n")
                scrollToBottom()
            }
        }.start()
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "*/*"
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        startActivityForResult(
            Intent.createChooser(intent, "Select Shell Script"),
            PICK_FILE_REQUEST
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_FILE_REQUEST && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                runScriptFile(uri)
            }
        }
    }

    private fun runScriptFile(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val reader = BufferedReader(InputStreamReader(inputStream))
            val scriptContent = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                scriptContent.append(line).append("\n")
            }
            reader.close()
            
            val useRoot = toggleRoot.isChecked
            appendOutput("\n[+] Executing script: ${uri.lastPathSegment}\n")
            appendOutput("[+] Root mode: $useRoot\n\n")
            
            // Create temp script file and execute
            Thread {
                val tempFile = createTempFile("script_", ".sh", cacheDir)
                tempFile.writeText(scriptContent.toString())
                tempFile.setExecutable(true)
                
                val result = RootExecutor.executeScript(tempFile.absolutePath, useRoot)
                tempFile.delete()
                
                handler.post {
                    if (result.output.isNotEmpty()) {
                        appendOutput(result.output)
                    }
                    if (result.error.isNotEmpty()) {
                        appendOutput("ERROR: ${result.error}")
                    }
                    appendOutput("\n[+] Script execution completed\n\n")
                    scrollToBottom()
                }
            }.start()
        } catch (e: Exception) {
            appendOutput("Error reading script: ${e.message}\n")
        }
    }

    private fun appendOutput(text: String) {
        tvTerminalOutput.append(text)
        scrollToBottom()
    }

    private fun scrollToBottom() {
        scrollView.post {
            scrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }
}
