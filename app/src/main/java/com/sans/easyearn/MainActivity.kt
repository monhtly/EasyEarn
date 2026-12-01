package com.sans.easyearn

import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.min

/**
 * Easy Earn — prototype only.
 *
 * DEMO TASKS ONLY: tapping "Complete" on a task just simulates finishing it
 * after a short delay and adds mock points. There is no real game, no real
 * survey, and no real money behind any of this.
 *
 * REAL PAYOUTS ARE NOT WIRED UP: the Redeem button only records a demo
 * redemption and deducts 500 points locally. No real Virtual Visa card
 * is issued. A real version would need:
 *   1. A survey/games offerwall provider (e.g. CPX Research, Pollfish,
 *      AdGem) that pays the app owner per completed survey/game, and
 *   2. A Visa payout provider (e.g. Tremendous, Tango) plus funding to
 *      actually buy the $5 Virtual Visa cards.
 * The app alone cannot create real money.
 *
 * Points math: 100 points = $1, so the $5 reward costs 500 points.
 * Balance and completed tasks persist in SharedPreferences.
 *
 * CPX Research: see CPX_APP_ID below. It is intentionally blank.
 * No CPX SDK is included and no CPX account or key exists in this
 * prototype. The publisher must sign up at cpx-research.com with
 * their OWN email and paste their own App ID in here.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val PREFS_NAME = "easy_earn_prefs"
        private const val KEY_POINTS = "points"
        private const val KEY_COMPLETED = "completed_tasks"
        private const val POINTS_PER_DOLLAR = 100
        private const val REWARD_POINTS = 500

        // CPX Research placeholder — intentionally blank.
        // Paste your CPX App ID here after signing up with your own email
        // at cpx-research.com. Do NOT use anyone else's email or key.
        // No CPX SDK is added, so the build stays on standard AndroidX only.
        private const val CPX_APP_ID = ""
    }

    private data class TaskDef(val id: String, val buttonId: Int, val points: Int)

    // Demo tasks. Completing all 8 earns 1280 points — enough for the
    // $5 reward (500 points), with 780 points to spare.
    // Top 3 tasks earn 510 points, so 3 tasks can unlock the reward.
    private val tasks = listOf(
        TaskDef("game_puzzle", R.id.btnGamePuzzle, 160),
        TaskDef("game_racing", R.id.btnGameRacing, 170),
        TaskDef("game_word", R.id.btnGameWord, 170),
        TaskDef("game_match", R.id.btnGameMatch, 170),
        TaskDef("survey_shopping", R.id.btnSurveyShopping, 150),
        TaskDef("survey_gaming", R.id.btnSurveyGaming, 160),
        TaskDef("survey_food", R.id.btnSurveyFood, 140),
        TaskDef("survey_tech", R.id.btnSurveyTech, 160)
    )

    private lateinit var prefs: SharedPreferences
    private var points: Int = 0
    private var completed: MutableSet<String> = mutableSetOf()

    private lateinit var homeView: LinearLayout
    private lateinit var tasksView: LinearLayout
    private lateinit var redeemView: LinearLayout
    private lateinit var pointsBalance: TextView
    private lateinit var dollarValue: TextView
    private lateinit var pointsProgress: ProgressBar
    private lateinit var progressText: TextView
    private lateinit var btnRedeem: Button
    private lateinit var redeemStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        points = prefs.getInt(KEY_POINTS, 0)
        completed = prefs.getStringSet(KEY_COMPLETED, emptySet())
            ?.toMutableSet() ?: mutableSetOf()

        homeView = findViewById(R.id.homeView)
        tasksView = findViewById(R.id.tasksView)
        redeemView = findViewById(R.id.redeemView)
        pointsBalance = findViewById(R.id.pointsBalance)
        dollarValue = findViewById(R.id.dollarValue)
        pointsProgress = findViewById(R.id.pointsProgress)
        progressText = findViewById(R.id.progressText)
        btnRedeem = findViewById(R.id.btnRedeem)
        redeemStatus = findViewById(R.id.redeemStatus)

        findViewById<Button>(R.id.btnNavHome).setOnClickListener { showScreen("home") }
        findViewById<Button>(R.id.btnNavTasks).setOnClickListener { showScreen("tasks") }
        findViewById<Button>(R.id.btnNavRedeem).setOnClickListener { showScreen("redeem") }
        findViewById<Button>(R.id.btnReset).setOnClickListener { confirmReset() }

        for (task in tasks) {
            setupTask(task)
        }

        btnRedeem.setOnClickListener { confirmRedeem() }

        showScreen("home")
        updateUi()
    }

    private fun showScreen(screen: String) {
        homeView.visibility = if (screen == "home") View.VISIBLE else View.GONE
        tasksView.visibility = if (screen == "tasks") View.VISIBLE else View.GONE
        redeemView.visibility = if (screen == "redeem") View.VISIBLE else View.GONE
    }

    private fun setupTask(task: TaskDef) {
        val button = findViewById<Button>(task.buttonId)
        if (completed.contains(task.id)) {
            button.text = "Done"
            button.isEnabled = false
            return
        }
        button.setOnClickListener {
            // Simulate completing the task: short delay, then award points.
            button.isEnabled = false
            button.text = "Completing..."
            Handler(Looper.getMainLooper()).postDelayed({
                points += task.points
                completed.add(task.id)
                save()
                updateUi()
                button.text = "Done"
                button.isEnabled = false
                Toast.makeText(
                    this,
                    "+${task.points} points",
                    Toast.LENGTH_SHORT
                ).show()
            }, 1500)
        }
    }

    /**
     * CPX Research stub — no real API is called.
     * Once the publisher has signed up at cpx-research.com with their
     * own email and pasted their CPX App ID into CPX_APP_ID above,
     * this is where the real CPX survey wall would be launched.
     * Until then it just tells the user CPX is not connected yet.
     */
    private fun openCpxSurveys() {
        if (CPX_APP_ID.isBlank()) {
            Toast.makeText(
                this,
                "CPX not connected yet - add your App ID",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        // TODO: launch the CPX Research survey wall with CPX_APP_ID.
        // (Requires adding the CPX SDK and its setup first — not
        // included here, so the CI build stays green as-is.)
        Toast.makeText(
            this,
            "CPX not connected yet - add your App ID",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun confirmRedeem() {
        if (points < REWARD_POINTS) return
        AlertDialog.Builder(this)
            .setTitle("Redeem Virtual Visa \$5?")
            .setMessage(
                "This will use 500 points.\n\n" +
                    "Demo only: no real Visa card will be issued."
            )
            .setPositiveButton("Redeem (demo)") { _, _ ->
                // Demo redemption only — no payout provider is called.
                points -= REWARD_POINTS
                save()
                updateUi()
                redeemStatus.text =
                    "Demo redemption recorded. No real Visa card was issued."
                Toast.makeText(
                    this,
                    "Demo redemption recorded",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmReset() {
        AlertDialog.Builder(this)
            .setTitle("Reset demo progress?")
            .setMessage("This clears your points and completed tasks.")
            .setPositiveButton("Reset") { _, _ ->
                points = 0
                completed.clear()
                save()
                updateUi()
                for (task in tasks) {
                    val button = findViewById<Button>(task.buttonId)
                    button.text = "Complete"
                    button.isEnabled = true
                }
                redeemStatus.text = ""
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun save() {
        prefs.edit()
            .putInt(KEY_POINTS, points)
            .putStringSet(KEY_COMPLETED, completed)
            .apply()
    }

    private fun updateUi() {
        pointsBalance.text = "$points points"
        val dollars = points.toDouble() / POINTS_PER_DOLLAR
        dollarValue.text = "\$%.2f".format(dollars)
        pointsProgress.progress = min(points, REWARD_POINTS)
        progressText.text = "$points / $REWARD_POINTS points to \$5"
        if (points >= REWARD_POINTS) {
            btnRedeem.isEnabled = true
            btnRedeem.text = "Redeem Virtual Visa \$5"
        } else {
            btnRedeem.isEnabled = false
            val needed = REWARD_POINTS - points
            btnRedeem.text = "Locked — need $needed more points"
        }
    }
}
