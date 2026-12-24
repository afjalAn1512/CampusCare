package app.adust.campus_care

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import app.adust.campus_care.data.local.createTokenStorage
import app.adust.campus_care.data.remote.CampusCareApi
import app.adust.campus_care.data.repository.AuthRepositoryImpl
import app.adust.campus_care.data.repository.ComplaintRepositoryImpl
import app.adust.campus_care.presentation.navigation.AppNavigation
import app.adust.campus_care.presentation.theme.CampusCareTheme
import app.adust.campus_care.presentation.viewmodel.CampusCareViewModel

@Composable
@Preview
fun App() {
    val viewModel = remember {
        val tokenStorage = createTokenStorage()
        val api = CampusCareApi(tokenProvider = { tokenStorage.loadSession()?.token })
        val authRepo = AuthRepositoryImpl(api = api, tokenStorage = tokenStorage)
        val complaintRepo = ComplaintRepositoryImpl(api = api)
        CampusCareViewModel(authRepository = authRepo, complaintRepository = complaintRepo)
    }

    CampusCareTheme {
        AppNavigation(viewModel = viewModel)
    }
}
