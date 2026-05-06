package com.sallak.app.utils

import platform.Foundation.NSDate
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.writeToFile
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation

fun saveImageToTempFile(image: UIImage): NSURL {
    val data = UIImageJPEGRepresentation(image, 0.9)!!
    val fileName = "temp_${NSDate().timeIntervalSince1970}.jpg"

    val tempDir = NSTemporaryDirectory()
    val filePath = tempDir + fileName

    data.writeToFile(filePath, true)

    return NSURL.fileURLWithPath(filePath)
}