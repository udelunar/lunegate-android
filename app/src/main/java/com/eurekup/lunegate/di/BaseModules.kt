package com.eurekup.lunegate.di

import android.content.Context
import android.speech.SpeechRecognizer
import com.eurekup.lunegate.data.audio.VoiceActionDeeplinkHandler
import com.eurekup.lunegate.data.audio.VoiceActionManager
import com.eurekup.lunegate.data.datasource.FirebaseAuthDatasource
import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource
import com.eurekup.lunegate.data.datasource.FirebaseMessagingDatasource
import com.eurekup.lunegate.data.datasource.FirebaseStorageDatasource
import com.eurekup.lunegate.data.datasource.LunegateDatasource
import com.eurekup.lunegate.data.datasource.PreferencesDatasource
import com.eurekup.lunegate.data.geofencing.GeofencingWrapper
import com.eurekup.lunegate.data.logging.CrashlyticsLogger
import com.eurekup.lunegate.data.network.interceptor.HeaderInterceptor
import com.eurekup.lunegate.data.network.service.ApiService
import com.eurekup.lunegate.data.nfc.NfcWrapper
import com.eurekup.lunegate.data.repository.BlindsDataRepository
import com.eurekup.lunegate.data.repository.BrightnessDataRepository
import com.eurekup.lunegate.data.repository.ChatDataRepository
import com.eurekup.lunegate.data.repository.CoolerDataRepository
import com.eurekup.lunegate.data.repository.HeatingDataRepository
import com.eurekup.lunegate.data.repository.HouseDataRepository
import com.eurekup.lunegate.data.repository.InvitationDataRepository
import com.eurekup.lunegate.data.repository.SecurityDataRepository
import com.eurekup.lunegate.data.repository.SessionDataRepository
import com.eurekup.lunegate.data.repository.ThemesDataRepository
import com.eurekup.lunegate.domain.repository.BlindsRepository
import com.eurekup.lunegate.domain.repository.BrightnessRepository
import com.eurekup.lunegate.domain.repository.ChatRepository
import com.eurekup.lunegate.domain.repository.CoolerRepository
import com.eurekup.lunegate.domain.repository.HeatingRepository
import com.eurekup.lunegate.domain.repository.HouseRepository
import com.eurekup.lunegate.domain.repository.InvitationRepository
import com.eurekup.lunegate.domain.repository.SecurityRepository
import com.eurekup.lunegate.domain.repository.SessionRepository
import com.eurekup.lunegate.domain.repository.ThemesRepository
import com.eurekup.lunegate.domain.usecases.ActivateAtmosphere
import com.eurekup.lunegate.domain.usecases.AddAtmosphere
import com.eurekup.lunegate.domain.usecases.ChangeCurrentHouse
import com.eurekup.lunegate.domain.usecases.ChangeSecurityCode
import com.eurekup.lunegate.domain.usecases.CheckUserSession
import com.eurekup.lunegate.domain.usecases.DecreaseCooler
import com.eurekup.lunegate.domain.usecases.DecreaseHeater
import com.eurekup.lunegate.domain.usecases.DoWait
import com.eurekup.lunegate.domain.usecases.GetBrightnessStream
import com.eurekup.lunegate.domain.usecases.GetChatMessagesStream
import com.eurekup.lunegate.domain.usecases.GetCurrentHouse
import com.eurekup.lunegate.domain.usecases.GetCurrentHouseStream
import com.eurekup.lunegate.domain.usecases.GetCurrentStatusStream
import com.eurekup.lunegate.domain.usecases.GetDaytimeZone
import com.eurekup.lunegate.domain.usecases.GetDynamicBrightnessStream
import com.eurekup.lunegate.domain.usecases.GetGeofenceStatus
import com.eurekup.lunegate.domain.usecases.GetHouseAtmospheresStream
import com.eurekup.lunegate.domain.usecases.GetHouseBlinds
import com.eurekup.lunegate.domain.usecases.GetHouseBlindsStream
import com.eurekup.lunegate.domain.usecases.GetHouseCapabilities
import com.eurekup.lunegate.domain.usecases.GetHouseCapabilityItems
import com.eurekup.lunegate.domain.usecases.GetHouseCooler
import com.eurekup.lunegate.domain.usecases.GetHouseCoolerStream
import com.eurekup.lunegate.domain.usecases.GetHouseEnabledCapabilities
import com.eurekup.lunegate.domain.usecases.GetHouseEnabledCapabilitiesStream
import com.eurekup.lunegate.domain.usecases.GetHouseHeating
import com.eurekup.lunegate.domain.usecases.GetHouseHeatingStream
import com.eurekup.lunegate.domain.usecases.GetHouseLocation
import com.eurekup.lunegate.domain.usecases.GetHouseSecurity
import com.eurekup.lunegate.domain.usecases.GetHouseSecurityStream
import com.eurekup.lunegate.domain.usecases.GetHousesForUser
import com.eurekup.lunegate.domain.usecases.GetUuid
import com.eurekup.lunegate.domain.usecases.IncreaseCooler
import com.eurekup.lunegate.domain.usecases.IncreaseHeater
import com.eurekup.lunegate.domain.usecases.MoveAllBlindsDown
import com.eurekup.lunegate.domain.usecases.MoveAllBlindsUp
import com.eurekup.lunegate.domain.usecases.MoveBlindDown
import com.eurekup.lunegate.domain.usecases.MoveBlindUp
import com.eurekup.lunegate.domain.usecases.ReadNfcCode
import com.eurekup.lunegate.domain.usecases.SaveAtmosphere
import com.eurekup.lunegate.domain.usecases.SaveUserSession
import com.eurekup.lunegate.domain.usecases.SendChatMessage
import com.eurekup.lunegate.domain.usecases.SendInvitationCode
import com.eurekup.lunegate.domain.usecases.SetBrightness
import com.eurekup.lunegate.domain.usecases.SetGeofence
import com.eurekup.lunegate.domain.usecases.SetGeofenceStatus
import com.eurekup.lunegate.domain.usecases.StopAllBlinds
import com.eurekup.lunegate.domain.usecases.StopBlind
import com.eurekup.lunegate.domain.usecases.TurnOffSecurity
import com.eurekup.lunegate.domain.usecases.TurnOffWarning
import com.eurekup.lunegate.domain.usecases.TurnOnCooler
import com.eurekup.lunegate.domain.usecases.TurnOnDynamicBrightness
import com.eurekup.lunegate.domain.usecases.TurnOnHeater
import com.eurekup.lunegate.domain.usecases.TurnOnSecurity
import com.eurekup.lunegate.domain.usecases.UpdateAtmosphere
import com.eurekup.lunegate.domain.usecases.UploadAtmosphereImage
import com.eurekup.lunegate.domain.usecases.VoiceActionRecognize
import com.eurekup.lunegate.ui.base.navigation.NavigatorLifecycle
import com.eurekup.lunegate.ui.navigation.AppNavigator
import com.eurekup.lunegate.ui.navigation.DialogNavigator
import com.eurekup.lunegate.viewmodel.MainViewModel
import com.eurekup.lunegate.viewmodel.RootViewModel
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.DialogCoordinator
import com.eurekup.lunegate.viewmodel.chat.ChatViewModel
import com.eurekup.lunegate.viewmodel.home.BlindViewModel
import com.eurekup.lunegate.viewmodel.home.CoolerViewModel
import com.eurekup.lunegate.viewmodel.home.HeatingViewModel
import com.eurekup.lunegate.viewmodel.home.HomeViewModel
import com.eurekup.lunegate.viewmodel.home.SecurityViewModel
import com.eurekup.lunegate.viewmodel.invitation.InvitationViewModel
import com.eurekup.lunegate.viewmodel.settings.EditSecurityViewModel
import com.eurekup.lunegate.viewmodel.settings.HouseViewModel
import com.eurekup.lunegate.viewmodel.settings.SettingsViewModel
import com.eurekup.lunegate.viewmodel.settings.VoiceActionViewModel
import com.eurekup.lunegate.viewmodel.themes.ThemesViewModel
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.LocationServices
import com.rocket.android.core.data.network.di.CoreDataNetworkProvider
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.data.network.commons.di.createApiClient
import com.rocket.core.data.network.commons.di.createOkHttpClient
import com.rocket.core.data.network.commons.interceptor.BaseHeaderInterceptor
import com.rocket.core.domain.di.CoreProvider
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.module.Module
import org.koin.dsl.module

@JvmField
val presentationModule: Module = module {
    single { NavigatorLifecycle() }

    single { AppNavigator() }
    single { AppCoordinator(appNavigator = get()) }

    single { DialogNavigator() }
    single { DialogCoordinator(dialogNavigator = get()) }

    single<CoroutineDispatcher> { Dispatchers.IO }

    //region ViewModel
    viewModel {
        RootViewModel(
            dispatcher = get(),
            appCoordinator = get(),
            doWait = get(),
            checkUserSession = get()
        )
    }

    viewModel {
        MainViewModel(
            dispatcher = get(),
            getDaytimeZone = get()
        )
    }

    viewModel {
        InvitationViewModel(
            dispatcher = get(),
            appCoordinator = get(),
            dialogCoordinator = get(),
            sendInvitationCode = get(),
            readNfcCode = get()
        )
    }

    viewModel {
        HomeViewModel(
            dispatcher = get(),
            getHouseLocation = get(),
            getHouseCapabilityItems = get(),
            getCurrentStatusStream = get()
        )
    }

    viewModel {
        HeatingViewModel(
            dispatcher = get(),
            appCoordinator = get(),
            getHouseHeatingStream = get(),
            decreaseHeater = get(),
            increaseHeater = get(),
            turnOnHeater = get()
        )
    }

    viewModel {
        CoolerViewModel(
            dispatcher = get(),
            appCoordinator = get(),
            getHouseCoolerStream = get(),
            decreaseCooler = get(),
            increaseCooler = get(),
            turnOnCooler = get()
        )
    }

    viewModel {
        BlindViewModel(
            dispatcher = get(),
            appCoordinator = get(),
            getHouseBlindsStream = get(),
            moveBlindUp = get(),
            moveBlindDown = get(),
            stopBlind = get(),
            moveAllBlindsUp = get(),
            moveAllBlindsDown = get(),
            stopAllBlinds = get()
        )
    }

    viewModel {
        SecurityViewModel(
            dispatcher = get(),
            appCoordinator = get(),
            dialogCoordinator = get(),
            getHouseSecurityStream = get(),
            turnOnSecurity = get(),
            turnOffSecurity = get(),
            turnOffWarning = get()
        )
    }

    viewModel {
        ThemesViewModel(
            dispatcher = get(),
            appCoordinator = get(),
            dialogCoordinator = get(),
            getHouseAtmospheresStream = get(),
            getHouseBlinds = get(),
            saveAtmosphere = get(),
            activateAtmosphere = get(),
            getHouseCapabilities = get()
        )
    }

    viewModel {
        ChatViewModel(
            dispatcher = get(),
            dialogCoordinator = get(),
            getUuid = get(),
            getChatMessages = get(),
            sendChatMessage = get()
        )
    }

    viewModel {
        SettingsViewModel(
            dispatcher = get(),
            appCoordinator = get(),
            dialogCoordinator = get(),
            getHouseCapabilities = get(),
            getBrightnessStream = get(),
            getDynamicBrightnessStream = get(),
            turnOnDynamicBrightness = get(),
            setBrightness = get(),
            setGeofence = get(),
            getGeofenceStatus = get()
        )
    }

    viewModel {
        HouseViewModel(
            dispatcher = get(),
            appCoordinator = get(),
            dialogCoordinator = get(),
            getHousesForUser = get(),
            changeCurrentHouse = get()
        )
    }

    viewModel {
        EditSecurityViewModel(
            dispatcher = get(),
            appCoordinator = get(),
            dialogCoordinator = get(),
            changeSecurityCode = get()
        )
    }

    viewModel {
        VoiceActionViewModel(
            dispatcher = get(),
            appCoordinator = get(),
            dialogCoordinator = get(),
            voiceActionRecognize = get()
        )
    }
    //endregion
}

@JvmField
val domainModule: Module = module {
    //region UseCases
    factory {
        DoWait()
    }

    factory {
        GetUuid(
            sessionRepository = get()
        )
    }

    factory {
        ReadNfcCode(
            nfcWrapper = get()
        )
    }

    factory {
        SendInvitationCode(
            invitationRepository = get(),
            getUuid = get(),
            saveUserSession = get(),
            checkUserSession = get()
        )
    }

    factory {
        CheckUserSession(
            sessionRepository = get()
        )
    }

    factory {
        SaveUserSession(
            sessionRepository = get()
        )
    }

    factory {
        GetCurrentHouse(
            sessionRepository = get()
        )
    }

    factory {
        GetCurrentHouseStream(
            sessionRepository = get()
        )
    }

    factory {
        GetDaytimeZone()
    }

    factory {
        GetHouseLocation(
            houseRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseCapabilities(
            houseRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseEnabledCapabilities(
            houseRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseEnabledCapabilitiesStream(
            houseRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseCapabilityItems(
            getHouseEnabledCapabilities = get(),
            getHouseEnabledCapabilitiesStream = get(),
            getHouseHeating = get(),
            getHouseCooler = get(),
            getHouseBlinds = get(),
            getHouseSecurity = get()
        )
    }

    factory {
        GetHouseHeating(
            heatingRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseHeatingStream(
            heatingRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseCooler(
            coolerRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseCoolerStream(
            coolerRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetCurrentStatusStream(
            houseRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseBlinds(
            blindsRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseBlindsStream(
            blindsRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseSecurity(
            securityRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseSecurityStream(
            securityRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetHouseAtmospheresStream(
            themesRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        SaveAtmosphere(
            getCurrentHouse = get(),
            getUuid = get(),
            addAtmosphere = get(),
            updateAtmosphere = get()
        )
    }

    factory {
        AddAtmosphere(
            themesRepository = get(),
            getCurrentHouse = get(),
            getUuid = get(),
            uploadAtmosphereImage = get()
        )
    }

    factory {
        UpdateAtmosphere(
            themesRepository = get(),
            getCurrentHouse = get(),
            getUuid = get(),
            uploadAtmosphereImage = get()
        )
    }

    factory {
        UploadAtmosphereImage(
            themesRepository = get(),
            getCurrentHouse = get(),
            getUuid = get()
        )
    }

    factory {
        ActivateAtmosphere(
            themesRepository = get(),
            getCurrentHouse = get(),
            getUuid = get()
        )
    }

    factory {
        GetHousesForUser(
            houseRepository = get(),
            getUuid = get()
        )
    }

    factory {
        ChangeCurrentHouse(
            getUuid = get(),
            saveUserSession = get(),
            checkUserSession = get()
        )
    }

    factory {
        ChangeSecurityCode(
            securityRepository = get(),
            getUuid = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        DecreaseHeater(
            heatingRepository = get(),
            getHouseHeating = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        IncreaseHeater(
            heatingRepository = get(),
            getHouseHeating = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        TurnOnHeater(
            heatingRepository = get(),
            getHouseHeating = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        DecreaseCooler(
            coolerRepository = get(),
            getHouseCooler = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        IncreaseCooler(
            coolerRepository = get(),
            getHouseCooler = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        TurnOnCooler(
            coolerRepository = get(),
            getHouseCooler = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        MoveBlindUp(
            blindsRepository = get(),
            getHouseBlinds = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        MoveBlindDown(
            blindsRepository = get(),
            getHouseBlinds = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        StopBlind(
            blindsRepository = get(),
            getHouseBlinds = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        MoveAllBlindsUp(
            blindsRepository = get(),
            getHouseBlinds = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        MoveAllBlindsDown(
            blindsRepository = get(),
            getHouseBlinds = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        StopAllBlinds(
            blindsRepository = get(),
            getHouseBlinds = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        TurnOnSecurity(
            securityRepository = get(),
            getHouseSecurity = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        TurnOffSecurity(
            securityRepository = get(),
            getHouseSecurity = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        TurnOffWarning(
            securityRepository = get(),
            getHouseSecurity = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetBrightnessStream(
            brightnessRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetDynamicBrightnessStream(
            brightnessRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        TurnOnDynamicBrightness(
            brightnessRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        SetBrightness(
            brightnessRepository = get(),
            getCurrentHouse = get()
        )
    }

    factory {
        GetGeofenceStatus(
            houseRepository = get()
        )
    }

    factory {
        SetGeofenceStatus(
            houseRepository = get()
        )
    }

    factory {
        SetGeofence(
            geofencingWrapper = get(),
            setGeofenceStatus = get(),
            getHouseLocation = get()
        )
    }

    factory {
        GetChatMessagesStream(
            chatRepository = get(),
            getUuid = get()
        )
    }

    factory {
        SendChatMessage(
            chatRepository = get(),
            getUuid = get()
        )
    }

    factory {
        VoiceActionRecognize(
            voiceActionManager = get()
        )
    }
    //endregion
}

@JvmField
val dataModule: Module = module {

    single<CrashLogger> {
        CrashlyticsLogger(
            debuggable = getPropertyOrNull(Property.PRINT_LOGS)?.toBoolean() ?: false
        )
    }

    single { Moshi.Builder().add(KotlinJsonAdapterFactory()).build() }

    single { NfcWrapper(context = androidContext()) }

    single {
        GeofencingWrapper(
            context = androidContext(),
            geofencingClient = get(),
            preferencesDatasource = get(),
            crashLogger = get()
        )
    }

    single<GeofencingClient> {
        LocationServices.getGeofencingClient(androidContext())
    }

    single<SpeechRecognizer> {
        SpeechRecognizer.createSpeechRecognizer(get<NavigatorLifecycle>().activity)
    }

    single {
        VoiceActionDeeplinkHandler(
            context = androidContext(),
            voiceActionManager = get(),
            crashLogger = get()
        )
    }

    single {
        VoiceActionManager(
            context = androidContext(),
            speechRecognizer = get(),
            preferencesDatasource = get(),
            crashLogger = get()
        )
    }

    //region Repositories
    factory<SessionRepository> {
        SessionDataRepository(
            firebaseAuthDatasource = get(),
            preferencesDatasource = get()
        )
    }

    factory<InvitationRepository> {
        InvitationDataRepository(
            lunegateDatasource = get()
        )
    }

    factory<HouseRepository> {
        HouseDataRepository(
            lunegateDatasource = get(),
            firebaseDatabaseDatasource = get(),
            preferencesDatasource = get()
        )
    }

    factory<BlindsRepository> {
        BlindsDataRepository(
            firebaseDatabaseDatasource = get()
        )
    }

    factory<CoolerRepository> {
        CoolerDataRepository(
            firebaseDatabaseDatasource = get()
        )
    }

    factory<HeatingRepository> {
        HeatingDataRepository(
            firebaseDatabaseDatasource = get()
        )
    }

    factory<SecurityRepository> {
        SecurityDataRepository(
            firebaseDatabaseDatasource = get(),
            lunegateDatasource = get()
        )
    }

    factory<ThemesRepository> {
        ThemesDataRepository(
            lunegateDatasource = get(),
            firebaseStorageDatasource = get(),
            firebaseDatabaseDatasource = get()
        )
    }

    factory<BrightnessRepository> {
        BrightnessDataRepository(
            firebaseDatabaseDatasource = get()
        )
    }

    factory<ChatRepository> {
        ChatDataRepository(
            firebaseMessagingDatasource = get()
        )
    }
    //endregion

    //region Datasources
    single {
        PreferencesDatasource(
            context = androidContext(),
            moshi = get()
        )
    }

    single { FirebaseAuthDatasource() }

    single {
        FirebaseDatabaseDatasource(
            crashLogger = get()
        )
    }

    single { FirebaseStorageDatasource() }

    single {
        FirebaseMessagingDatasource(
            context = androidContext(),
            crashLogger = get()
        )
    }

    single {
        LunegateDatasource(
            apiService = get(),
            crashLogger = get()
        )
    }
    //endregion

    //region ApiServices
    single<BaseHeaderInterceptor> { HeaderInterceptor() }

    single<HttpLoggingInterceptor> {
        val debuggable = getPropertyOrNull(Property.PRINT_LOGS)?.toBoolean() ?: false
        HttpLoggingInterceptor().apply {
            level = if (debuggable) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    single<OkHttpClient> {
        val coreDataNetworkProvider = provideCoreDataNetworkProvider(androidContext())
        createOkHttpClient(
            connectionInterceptor = coreDataNetworkProvider.connectionInterceptor,
            headerInterceptor = get(),
            loggingInterceptor = get()
        )
    }

    single<ApiService> {
        createApiClient<ApiService>(
            okHttpClient = get(),
            baseUrl = getPropertyOrNull(Property.API_URL) ?: "http://foo"
        )
    }
    //endregion
}

@JvmField
val baseModules = listOf(presentationModule, domainModule, dataModule)

object Property {
    const val API_URL = "API_URL"
    const val PRINT_LOGS = "PRINT_LOGS"
}

fun provideCoreDataNetworkProvider(context: Context): CoreDataNetworkProvider =
    CoreDataNetworkProvider.getInstance(context)