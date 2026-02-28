package com.eurekup.lunegate.data.nfc

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.IntentFilter.MalformedMimeTypeException
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.eurekup.lunegate.R
import com.eurekup.lunegate.data.error.DataFailure
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.crashreporting.logger.LogLevel
import com.rocket.core.domain.error.Failure
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.android.inject
import java.io.UnsupportedEncodingException
import java.nio.charset.Charset
import java.util.Arrays
import kotlin.experimental.and

@Suppress("TooManyFunctions")
open class NfcActivity : AppCompatActivity() {
    private val nfcAdapter: NfcAdapter? by lazy { NfcAdapter.getDefaultAdapter(this) }
    private lateinit var code: String

    private val crashLogger by inject<CrashLogger>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transparent)
        title = ""

        initNfc()
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.let { setupForegroundDispatch(this, it) }
    }

    override fun onPause() {
        nfcAdapter?.let { stopForegroundDispatch(this, it) }
        super.onPause()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun initNfc() {
        nfcAdapter?.let { adapter ->
            if (adapter.isEnabled.not()) {
                finishWithNfcReaded(DataFailure.NfcDisabled)
            } else {
                handleIntent(intent)
            }
        } ?: finishWithNfcReaded(DataFailure.NfcNotSupported)
    }

    private fun handleIntent(intent: Intent?) {
        intent?.action?.let { action ->
            if (NfcAdapter.ACTION_NDEF_DISCOVERED == action) {
                val type = intent.type
                if (MIME_TEXT_PLAIN == type) {
                    val tag: Tag? = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
                    tag?.let { ndefRead(it) } ?: run {
                        crashLogger.log("NfcActivity Tag null", logLevel = LogLevel.DEBUG)
                    }
                } else {
                    crashLogger.log("NfcActivity Wrong mime type: $type", logLevel = LogLevel.DEBUG)
                }
            } else if (NfcAdapter.ACTION_TECH_DISCOVERED == action) {
                // In case we would still use the Tech Discovered Intent
                val tag: Tag? = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
                tag?.let {
                    val techList: Array<String> = it.techList
                    val searchedTech = Ndef::class.java.name
                    for (tech in techList) {
                        if (searchedTech == tech) {
                            ndefRead(it)
                            break
                        }
                    }
                } ?: run {
                    crashLogger.log("NfcActivity Tag null", logLevel = LogLevel.DEBUG)
                }
            }
        } ?: run {
            crashLogger.log("NfcActivity no action", logLevel = LogLevel.DEBUG)
        }
    }

    private fun setupForegroundDispatch(nfcActivity: NfcActivity, nfcAdapter: NfcAdapter) {
        val intent = Intent(nfcActivity.applicationContext, nfcActivity.javaClass)
        intent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP

        val pendingIntent =
            PendingIntent.getActivity(nfcActivity.applicationContext, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val filters = arrayOfNulls<IntentFilter>(1)
        val techList =
            arrayOf<Array<String>>()

        // Notice that this is the same filter as in our manifest.

        // Notice that this is the same filter as in our manifest.
        filters[0] = IntentFilter()
        filters[0]!!.addAction(NfcAdapter.ACTION_NDEF_DISCOVERED)
        filters[0]!!.addCategory(Intent.CATEGORY_DEFAULT)
        try {
            filters[0]!!.addDataType(MIME_TEXT_PLAIN)
        } catch (e: MalformedMimeTypeException) {
            throw RuntimeException("Check your mime type.")
        }

        nfcAdapter.enableForegroundDispatch(nfcActivity, pendingIntent, filters, techList)
    }

    private fun stopForegroundDispatch(nfcActivity: NfcActivity, nfcAdapter: NfcAdapter) {
        nfcAdapter.disableForegroundDispatch(nfcActivity)
    }

    private fun ndefRead(tag: Tag) {
        runBlocking {
            val ndef: Ndef? = Ndef.get(tag)

            ndef?.let {
                val ndefMessage = it.cachedNdefMessage
                val records = ndefMessage.records
                for (ndefRecord in records) {
                    if (ndefRecord.tnf == NdefRecord.TNF_WELL_KNOWN && Arrays.equals(
                            ndefRecord.type,
                            NdefRecord.RTD_TEXT
                        )
                    ) {
                        try {
                            finishWithNfcReaded(readText(ndefRecord))
                        } catch (e: UnsupportedEncodingException) {
                            finishWithNfcReaded(DataFailure.NfcNotSupported)
                            crashLogger.log("NdefReaderTask Unsupported Encoding $e")
                        }
                    }
                }
            } ?: finishWithNfcReaded(DataFailure.NfcNotSupported)
        }
    }

    @Throws(UnsupportedEncodingException::class)
    private fun readText(record: NdefRecord): String {
        /*
         * See NFC forum specification for "Text Record Type Definition" at 3.2.1
         *
         * http://www.nfc-forum.org/specs/
         *
         * bit_7 defines encoding
         * bit_6 reserved for future use, must be 0
         * bit_5..0 length of IANA language code
         */
        val payload = record.payload

        // Get the Text Encoding
        val textEncoding: Charset =
            if ((payload[0] and 128.toByte()).toInt() == 0) Charsets.UTF_8 else Charsets.UTF_16

        // Get the Language Code
        val languageCodeLength: Int = (payload[0] and 51).toInt()

        // String languageCode = new String(payload, 1, languageCodeLength, "US-ASCII");
        // e.g. "en"

        // Get the Text
        return String(
            payload,
            languageCodeLength + 1,
            payload.size - languageCodeLength - 1,
            textEncoding
        )
    }

    private fun finishWithNfcReaded(code: String) {
        finish()
        onSuccess(code)
    }

    private fun finishWithNfcReaded(failure: Failure) {
        finish()
        onError(failure)
    }

    companion object Navigator {
        const val MIME_TEXT_PLAIN = "text/plain"

        var onSuccess: (String) -> Unit = {}
        var onError: (Failure) -> Unit = {}

        fun open(
            context: Context,
            onSuccess: (String) -> Unit = {},
            onError: (Failure) -> Unit = {}
        ) {

            this.onSuccess = onSuccess
            this.onError = onError

            val intent = Intent(context, NfcActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        }
    }
}
