package com.example.campsitereservationsystem

suspend fun MultiLotteryDraw(
    lottery: MultiCampsiteLottery,
    repository: MultiCampsiteLotteryRepository
): Map<String, List<User>> {

    // Make sure there are campsites and entrants.
    if (
        lottery.campsiteIds.isEmpty() ||
        lottery.waitingList.isEmpty()
    ) {
        return emptyMap()
    }

    // Select the winners randomly.
    val selectedWinners = if (
        lottery.waitingList.size <= lottery.numWinners
    ) {
        lottery.waitingList.shuffled()
    } else {
        lottery.waitingList.shuffled()
            .take(lottery.numWinners)
    }

    val campsiteCount = lottery.campsiteIds.size

    // Divide winners as evenly as possible.
    val winnersPerCampsite =
        selectedWinners.size / campsiteCount

    // Any remainder goes to the last campsite.
    val remainder =
        selectedWinners.size % campsiteCount

    val assignments = mutableMapOf<String, List<User>>()

    var currentIndex = 0

    lottery.campsiteIds.forEachIndexed { index, campsiteId ->

        val numberOfWinners = if (index == campsiteCount - 1) {
            winnersPerCampsite + remainder
        } else {
            winnersPerCampsite
        }

        val campsiteWinners = selectedWinners
            .drop(currentIndex)
            .take(numberOfWinners)

        assignments[campsiteId] = campsiteWinners

        currentIndex += numberOfWinners
    }

    // Convert assignments into campsite ID -> entrant ID.
    val savedAssignments = assignments.mapValues { entry ->

        entry.value.map { entrant ->
            entrant.id
        }
    }

    // Save the shared winners and their campsite assignments.
    val saved = repository.saveMultiLotteryDraw(
        lotteryId = lottery.id,
        winners = selectedWinners,
        assignments = savedAssignments
    )

    if (!saved) {
        return emptyMap()
    }

    return assignments
}