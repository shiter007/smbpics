package com.smbpics

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var smbClient: SmbClient
    private lateinit var fileAdapter: FileAdapter
    private lateinit var connectionSettings: ConnectionSettings

    private lateinit var imageViewLeft: ImageView
    private lateinit var imageViewRight: ImageView
    private lateinit var tvLeftImageName: TextView
    private lateinit var tvLeftImageInfo: TextView
    private lateinit var tvRightImageName: TextView
    private lateinit var tvRightImageInfo: TextView
    private lateinit var tvPageInfo: TextView
    private lateinit var etSearch: EditText
    private lateinit var spinnerSort: Spinner
    private lateinit var layoutDualImage: LinearLayout
    private lateinit var layoutFileBrowser: LinearLayout
    private lateinit var recyclerViewFiles: RecyclerView

    private lateinit var btnConnect: Button
    private lateinit var btnPrevious: Button
    private lateinit var btnNext: Button
    private lateinit var btnBrowse: Button

    private var currentImages: List<SmbImageFile> = emptyList()
    private var currentIndex = 0
    private var currentDirectory = ""
    private var isConnected = false
    private var isBrowserMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        smbClient = SmbClient()
        connectionSettings = ConnectionSettings(this)
        initViews()
        setupSortSpinner()
        setupListeners()
    }

    private fun initViews() {
        imageViewLeft = findViewById(R.id.imageViewLeft)
        imageViewRight = findViewById(R.id.imageViewRight)
        tvLeftImageName = findViewById(R.id.tvLeftImageName)
        tvLeftImageInfo = findViewById(R.id.tvLeftImageInfo)
        tvRightImageName = findViewById(R.id.tvRightImageName)
        tvRightImageInfo = findViewById(R.id.tvRightImageInfo)
        tvPageInfo = findViewById(R.id.tvPageInfo)
        etSearch = findViewById(R.id.etSearch)
        spinnerSort = findViewById(R.id.spinnerSort)
        layoutDualImage = findViewById(R.id.layoutDualImage)
        layoutFileBrowser = findViewById(R.id.layoutFileBrowser)
        recyclerViewFiles = findViewById(R.id.recyclerViewFiles)

        // Initialize button references
        btnConnect = findViewById(R.id.btnConnect)
        btnPrevious = findViewById(R.id.btnPrevious)
        btnNext = findViewById(R.id.btnNext)
        btnBrowse = findViewById(R.id.btnBrowse)

        // Setup file browser
        fileAdapter = FileAdapter(smbClient) { file ->
            if (file.isDirectory) {
                currentDirectory = file.path
                loadImages()
            } else {
                // Switch to image view mode and show selected image
                isBrowserMode = false
                updateViewMode()
                val imageIndex = currentImages.indexOfFirst { it.path == file.path }
                if (imageIndex != -1) {
                    currentIndex = imageIndex
                    displayImages()
                }
            }
        }

        recyclerViewFiles.layoutManager = GridLayoutManager(this, 4)
        recyclerViewFiles.adapter = fileAdapter
    }

    private fun setupSortSpinner() {
        val sortOptions = arrayOf("名称升序", "名称降序", "大小升序", "大小降序", "日期升序", "日期降序")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, sortOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSort.adapter = adapter

        spinnerSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (isConnected) {
                    loadImages()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupListeners() {
        btnConnect.setOnClickListener {
            showConnectionDialog()
        }

        btnPrevious.setOnClickListener {
            if (currentIndex > 1) {
                currentIndex -= 2
                displayImages()
            }
        }

        btnNext.setOnClickListener {
            if (currentIndex < currentImages.size - 2) {
                currentIndex += 2
                displayImages()
            }
        }

        btnBrowse.setOnClickListener {
            isBrowserMode = !isBrowserMode
            updateViewMode()
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isConnected) {
                    searchImages(s.toString())
                }
            }
        })
    }

    private fun updateButtonHighlight() {
        // Update connection button based on connection status
        btnConnect.isSelected = isConnected
        btnConnect.text = if (isConnected) "已连接" else "连接"

        // Update browse button based on current mode
        btnBrowse.isSelected = isBrowserMode

        // Update navigation buttons based on availability and current state
        val canGoPrevious = currentIndex > 1
        val canGoNext = currentIndex < currentImages.size - 2

        btnPrevious.isEnabled = canGoPrevious
        btnNext.isEnabled = canGoNext

        // Visual feedback for enabled/disabled state
        btnPrevious.alpha = if (canGoPrevious) 1.0f else 0.5f
        btnNext.alpha = if (canGoNext) 1.0f else 0.5f
    }

    private fun showConnectionDialog() {
        val dialogView = layoutInflater.inflate(R.layout.connection_dialog, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        // Load saved connection settings
        val lastConnection = connectionSettings.getLastConnection()
        dialogView.findViewById<EditText>(R.id.etServerAddress).setText(lastConnection.serverAddress)
        dialogView.findViewById<EditText>(R.id.etShareName).setText(lastConnection.shareName)
        dialogView.findViewById<EditText>(R.id.etUsername).setText(lastConnection.username)
        dialogView.findViewById<EditText>(R.id.etPassword).setText(lastConnection.password)

        dialogView.findViewById<Button>(R.id.btnClear).setOnClickListener {
            connectionSettings.clearConnection()
            dialogView.findViewById<EditText>(R.id.etServerAddress).setText("")
            dialogView.findViewById<EditText>(R.id.etShareName).setText("")
            dialogView.findViewById<EditText>(R.id.etUsername).setText("")
            dialogView.findViewById<EditText>(R.id.etPassword).setText("")
        }

        dialogView.findViewById<Button>(R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(R.id.btnConnect).setOnClickListener {
            val serverAddress = dialogView.findViewById<EditText>(R.id.etServerAddress).text.toString()
            val shareName = dialogView.findViewById<EditText>(R.id.etShareName).text.toString()
            val username = dialogView.findViewById<EditText>(R.id.etUsername).text.toString()
            val password = dialogView.findViewById<EditText>(R.id.etPassword).text.toString()

            if (serverAddress.isNotEmpty() && shareName.isNotEmpty()) {
                // Save connection settings
                val config = SmbConnectionConfig(serverAddress, shareName, username, password)
                connectionSettings.saveConnection(config)

                connectToSmb(serverAddress, shareName, username, password)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "请填写服务器地址和共享名称", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun connectToSmb(serverAddress: String, shareName: String, username: String, password: String) {
        lifecycleScope.launch {
            val connected = smbClient.connect(serverAddress, shareName, username, password)
            if (connected) {
                isConnected = true
                Toast.makeText(this@MainActivity, "连接成功", Toast.LENGTH_SHORT).show()
                updateButtonHighlight()
                loadImages()
            } else {
                Toast.makeText(this@MainActivity, "连接失败", Toast.LENGTH_SHORT).show()
                updateButtonHighlight()
            }
        }
    }

    private fun loadImages() {
        if (!isConnected) return

        lifecycleScope.launch {
            val sortType = when (spinnerSort.selectedItemPosition) {
                0 -> SortType.NAME_ASC
                1 -> SortType.NAME_DESC
                2 -> SortType.SIZE_ASC
                3 -> SortType.SIZE_DESC
                4 -> SortType.DATE_ASC
                5 -> SortType.DATE_DESC
                else -> SortType.NAME_ASC
            }

            currentImages = smbClient.listImages(currentDirectory, sortType)
            currentIndex = 0

            if (isBrowserMode) {
                fileAdapter.submitList(currentImages)
            } else {
                displayImages()
            }
            updateButtonHighlight()
        }
    }

    private fun searchImages(query: String) {
        if (!isConnected || query.isEmpty()) {
            loadImages()
            return
        }

        lifecycleScope.launch {
            val sortType = when (spinnerSort.selectedItemPosition) {
                0 -> SortType.NAME_ASC
                1 -> SortType.NAME_DESC
                2 -> SortType.SIZE_ASC
                3 -> SortType.SIZE_DESC
                4 -> SortType.DATE_ASC
                5 -> SortType.DATE_DESC
                else -> SortType.NAME_ASC
            }

            currentImages = smbClient.searchImages(query, currentDirectory, sortType)
            currentIndex = 0

            if (isBrowserMode) {
                fileAdapter.submitList(currentImages)
            } else {
                displayImages()
            }
            updateButtonHighlight()
        }
    }

    private fun updateViewMode() {
        if (isBrowserMode) {
            layoutDualImage.visibility = View.GONE
            layoutFileBrowser.visibility = View.VISIBLE
            btnBrowse.text = "图片模式"
            loadImages()
        } else {
            layoutDualImage.visibility = View.VISIBLE
            layoutFileBrowser.visibility = View.GONE
            btnBrowse.text = "浏览模式"
            displayImages()
        }
        updateButtonHighlight()
    }

    private fun displayImages() {
        if (currentImages.isEmpty()) return

        val leftIndex = currentIndex
        val rightIndex = currentIndex + 1

        // Update page info
        val totalPages = (currentImages.size + 1) / 2
        val currentPage = (currentIndex / 2) + 1
        tvPageInfo.text = "$currentPage / $totalPages"

        // Display left image
        if (leftIndex < currentImages.size) {
            val leftImage = currentImages[leftIndex]
            displaySingleImage(leftImage, imageViewLeft, tvLeftImageName, tvLeftImageInfo, true)
        } else {
            clearImageView(imageViewLeft, tvLeftImageName, tvLeftImageInfo)
        }

        // Display right image
        if (rightIndex < currentImages.size) {
            val rightImage = currentImages[rightIndex]
            displaySingleImage(rightImage, imageViewRight, tvRightImageName, tvRightImageInfo, false)
        } else {
            clearImageView(imageViewRight, tvRightImageName, tvRightImageInfo)
        }

        updateButtonHighlight()
    }

    private fun displaySingleImage(
        imageFile: SmbImageFile,
        imageView: ImageView,
        nameView: TextView,
        infoView: TextView,
        isLeft: Boolean
    ) {
        nameView.text = imageFile.name
        infoView.text = formatFileInfo(imageFile)

        lifecycleScope.launch {
            val imageData = smbClient.downloadImage(imageFile.path)
            imageData?.let { data ->
                Glide.with(this@MainActivity)
                    .load(data)
                    .into(imageView)
            }
        }
    }

    private fun clearImageView(imageView: ImageView, nameView: TextView, infoView: TextView) {
        imageView.setImageDrawable(null)
        nameView.text = ""
        infoView.text = ""
    }

    private fun formatFileInfo(file: SmbImageFile): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val date = Date(file.lastModified)
        val size = formatFileSize(file.size)
        return "$size | ${dateFormat.format(date)}"
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
            else -> "${bytes / (1024 * 1024 * 1024)} GB"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        smbClient.disconnect()
    }
}