package com.grem.ggrc.model

import com.grem.ggrc.model.inspection.Farm
import com.grem.ggrc.model.inspection.Item

data class QrData(
    var items: List<Item>? = null,
    var farm: Farm? = null,
)








