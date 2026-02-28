package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right
import java.util.Calendar

class GetDaytimeZone : BaseUseCase<DayTimeZone, None>() {

    override fun run(params: None?): Either<Failure, DayTimeZone> {
        val calendar = Calendar.getInstance()

        calendar.set(Calendar.HOUR_OF_DAY, MORNING_HOUR)
        calendar.set(Calendar.MINUTE, 0)
        val morningDate = calendar.time

        calendar.set(Calendar.HOUR_OF_DAY, AFTERNOON_HOUR)
        calendar.set(Calendar.MINUTE, 0)
        val afternoonDate = calendar.time

        calendar.set(Calendar.HOUR_OF_DAY, EVENING_HOUR)
        calendar.set(Calendar.MINUTE, 0)
        val eveningDate = calendar.time

        calendar.set(Calendar.HOUR_OF_DAY, NIGHT_HOUR)
        calendar.set(Calendar.MINUTE, 0)
        val nightDate = calendar.time

        val currentDate = Calendar.getInstance().time

        return when {
            currentDate.before(morningDate) -> Right(DayTimeZone.NIGHT)
            currentDate.after(morningDate) && currentDate.before(afternoonDate) -> Right(DayTimeZone.MORNING)
            currentDate.after(afternoonDate) && currentDate.before(eveningDate) -> Right(DayTimeZone.AFTERNOON)
            currentDate.after(eveningDate) && currentDate.before(nightDate) -> Right(DayTimeZone.EVENING)
            currentDate.after(nightDate) -> Right(DayTimeZone.NIGHT)
            else -> Left(Failure.GenericFailure())
        }
    }

    companion object {
        const val MORNING_HOUR = 6
        const val AFTERNOON_HOUR = 12
        const val EVENING_HOUR = 18
        const val NIGHT_HOUR = 22
    }
}
