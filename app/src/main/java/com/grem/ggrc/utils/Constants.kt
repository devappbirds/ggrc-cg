package com.grem.ggrc.utils

import com.grem.ggrc.BuildConfig
import com.grem.ggrc.model.settings.Duration
import java.util.concurrent.TimeUnit

object Constants {

    const val APP_HTTP_EXCEPTION_CODE = 999
    const val APP_INSPECTION_ALREADY_SUBMITTED = 600

    val DEFAULT_DURATION = Duration(name = "30 Days", value = 30, timeUnit = TimeUnit.DAYS)

    //Default Photo Height and Width
    const val PHOTO_WIDTH = 918
    const val PHOTO_HEIGHT = 1632

    const val FIELD_HEIGHT = 0
    const val FIELD_WIDTH = 1

    //Directory
    const val PHOTO_STORAGE_DIRECTORY = "inspection_photos"

    //Size Value
    const val UNIT_KB = 1
    const val UNIT_MB = 2
    const val UNIT_GB = 3

    //WorkManager Tag
    const val CLEAN_UP_TAG = "cleanUpTask"

    //Authority
    const val FILE_AUTHORITY = "${BuildConfig.APPLICATION_ID}.provider"

    //QR Fields
    const val ITEMS_H = "itemsH"
    const val ITEMS_F = "itemsF"
    const val FARM = "farm"

    //Local Data
    const val INSPECTOR_DATA: String = "inspector_data"
    const val DURATION_SETTING: String = "duration_setting"
    const val CAMERA_SETTING: String = "camera_settings"
    const val CLEAN_UP_LOG: String = "clean_up_executed"
    const val PREFERENCES: String = "preferences"

    //Intent Extras
    const val EXTRA_QR_DATA = "qr_data"

    //Bundle
    const val BUNDLE_QR = "qr_json"
    const val BUNDLE_FARM = "farm_json"
    const val BUNDLE_ITEMS = "items_json"
    const val BUNDLE_PHOTO = "photo_json"
    const val BUNDLE_APPLICATION_TYPE = "application_type"
    const val BUNDLE_REG_NO = "reg_no"
    const val BUNDLE_ITEM_TITLE = "item_title"

    //Error
    const val ACCOUNT_LOCKED = "AccountLocked"

    //Inspection Types
    const val INSPECTION_TYPE_SPRINKLER = "S"
    const val INSPECTION_TYPE_MINI_SPRINKLER = "M"
    const val INSPECTION_TYPE_DRIP = "D"

    //Inspection Screens
    const val INSPECTION_SCREEN_FARM_INFO = "Farm Information"
    const val INSPECTION_SCREEN_FARM_HEAD = "Mat Group - Head"
    const val INSPECTION_SCREEN_FARM_FIELD = "Mat Group - Field"
    const val INSPECTION_SCREEN_TRIAL_RUN = "Trial Run Results"
    const val INSPECTION_SCREEN_PHOTO = "Photographs"

    //Inspection Trial Run
    const val INSPECTION_TRIAL_HEAD_PRESSURE = 1
    const val INSPECTION_TRIAL_PRESSURE_LATERAL = 2
    const val INSPECTION_TRIAL_MINI_SPRINKLER = 3
    const val INSPECTION_TRIAL_LEAKAGE_READING = 4
    const val INSPECTION_TRIAL_GROMMET_SPACING = 5
    const val INSPECTION_TRIAL_GROMMET_COUNT = 6

    //Inspection Image
    const val INSPECTION_PHOTO_FARMER = 0
    const val INSPECTION_PHOTO_HEAD_FIELD = 1
    const val INSPECTION_PHOTO_SUPPLIER = 2

    //Inspection Image Types
    const val INSPECTION_PHOTO_TYPE_FARMER = "FARM"
    const val INSPECTION_PHOTO_TYPE_HEAD_FIELD = "UNIT"
    const val INSPECTION_PHOTO_TYPE_SUPPLIER = "SUPPLIER"

    //Inspection Operation
    const val INSPECTION_SUBMIT_LATER = "save_as_draft"
    const val INSPECTION_SUBMIT_PHOTO = "submit_inspection_photo"
    const val INSPECTION_SUBMIT = "submit_whole_inspection"

    //Navigation Operation
    const val NAVIGATION_OPERATION_NEXT = 0
    const val NAVIGATION_OPERATION_BACK = 1

    const val INSPECTION_PREFERENCE = "InspectionPreference"
}