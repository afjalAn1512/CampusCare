package app.adust.campus_care

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import app.adust.campus_care.data.firebase.createFirebaseDataSource
import app.adust.campus_care.data.local.createTokenStorage
import app.adust.campus_care.data.repository.FirebaseAuthRepositoryImpl
import app.adust.campus_care.data.repository.FirebaseComplaintRepositoryImpl
import app.adust.campus_care.presentation.navigation.AppNavigation
import app.adust.campus_care.presentation.theme.CampusCareTheme
import app.adust.campus_care.presentation.viewmodel.CampusCareViewModel

@Composable
@Preview
fun App() {
    val viewModel = remember {
        val tokenStorage = createTokenStorage()
        val firebase = createFirebaseDataSource()
        val authRepo = FirebaseAuthRepositoryImpl(firebase = firebase, tokenStorage = tokenStorage)
        val complaintRepo = FirebaseComplaintRepositoryImpl(firebase = firebase)
        CampusCareViewModel(authRepository = authRepo, complaintRepository = complaintRepo)
    }

    CampusCareTheme {
        AppNavigation(viewModel = viewModel)
    }
}
