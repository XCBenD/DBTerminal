package com.root.terminal

import java.io.BufferedReader
import java.io.DataOutputStream
import java.io.InputStreamReader

class RootExecutor {

    data class CommandResult(
        val output: String,
        val error: String,
        val exitCode: Int
    )

    companion object {
        fun checkRootAccess(): Boolean {
            return try {
                val process = Runtime.getRuntime().exec("su")
                val os = DataOutputStream(process.outputStream)
                os.writeBytes("exit\n")
                os.flush()
                val exitCode = process.waitFor()
                exitCode == 0
            } catch (e: Exception) {
                false
            }
        }

        fun executeCommand(command: String, useRoot: Boolean): CommandResult {
            return try {
                val process = if (useRoot) {
                    Runtime.getRuntime().exec("su")
                } else {
                    Runtime.getRuntime().exec("sh")
                }

                val os = DataOutputStream(process.outputStream)
                os.writeBytes("$command\n")
                os.writeBytes("exit\n")
                os.flush()

                val stdout = BufferedReader(InputStreamReader(process.inputStream))
                val stderr = BufferedReader(InputStreamReader(process.errorStream))

                val output = StringBuilder()
                val error = StringBuilder()

                var line: String?
                while (stdout.readLine().also { line = it } != null) {
                    output.append(line).append("\n")
                }

                while (stderr.readLine().also { line = it } != null) {
                    error.append(line).append("\n")
                }

                val exitCode = process.waitFor()
                os.close()
                stdout.close()
                stderr.close()

                CommandResult(output.toString(), error.toString(), exitCode)
            } catch (e: Exception) {
                CommandResult("", "Error: ${e.message}", -1)
            }
        }

        fun executeScript(scriptPath: String, useRoot: Boolean): CommandResult {
            return executeCommand("sh $scriptPath", useRoot)
        }
    }
}
