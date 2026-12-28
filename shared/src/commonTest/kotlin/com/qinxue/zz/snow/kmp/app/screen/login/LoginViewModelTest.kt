package com.qinxue.zz.snow.kmp.app.screen.login

import com.qinxue.zz.snow.kmp.app.network.base.ApiError
import com.qinxue.zz.snow.kmp.app.network.base.ApiResult
import com.qinxue.zz.snow.kmp.app.network.api.auth.AuthApi
import com.qinxue.zz.snow.kmp.app.network.api.auth.LoginData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeAuthApi(
    private val result: ApiResult<LoginData>,
) : AuthApi() {
    override suspend fun login(
        username: String,
        password: String,
    ): ApiResult<LoginData> = result
}

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @Test
    fun login_success_emits_success_event() {
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val viewModel =
                    LoginViewModel(
                        FakeAuthApi(
                            ApiResult.Success(
                                LoginData(appKey = "app-key", uid = "uid-1", token = "token-1"),
                            ),
                        ),
                    )
                val events = mutableListOf<LoginEvent>()
                val collectorJob =
                    launch(UnconfinedTestDispatcher(testScheduler)) {
                        viewModel.events.collect { events += it }
                    }

                viewModel.onAccountChange("alice")
                viewModel.onPasswordChange("secret")
                viewModel.login()
                advanceUntilIdle()

                assertFalse(viewModel.uiState.value.isLoading)
                assertNull(viewModel.uiState.value.errorMessage)
                assertEquals<List<LoginEvent>>(listOf(LoginEvent.Success), events)
                collectorJob.cancel()
            } finally {
                Dispatchers.resetMain()
            }
        }
    }

    @Test
    fun login_business_failure_sets_error_message() {
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val viewModel =
                    LoginViewModel(
                        FakeAuthApi(
                            ApiResult.Failure(
                                ApiError.Business(code = 10104, msg = "Username and Password not match."),
                            ),
                        ),
                    )
                val events = mutableListOf<LoginEvent>()
                val collectorJob =
                    launch(UnconfinedTestDispatcher(testScheduler)) {
                        viewModel.events.collect { events += it }
                    }

                viewModel.onAccountChange("alice")
                viewModel.onPasswordChange("wrong")
                viewModel.login()
                advanceUntilIdle()

                assertFalse(viewModel.uiState.value.isLoading)
                assertEquals("账号或密码错误", viewModel.uiState.value.errorMessage)
                assertTrue(events.isEmpty())
                collectorJob.cancel()
            } finally {
                Dispatchers.resetMain()
            }
        }
    }
}
