package com.switchcontrol.app.scanner

import com.switchcontrol.app.domain.model.ScanStrategy
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanSequenceFactoryTest {

    @Test
    fun `factory builds the engine matching each strategy`() {
        assertTrue(
            createScanSequence(ScanStrategy.SEQUENTIAL, 5, 2) is SequentialScanEngine
        )
        assertTrue(
            createScanSequence(ScanStrategy.ROW_COLUMN, 5, 2) is RowColumnScanEngine
        )
        assertTrue(
            createScanSequence(ScanStrategy.GROUP, 5, 2, 3) is GroupScanEngine
        )
    }
}
