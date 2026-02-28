package com.eurekup.lunegate.domain.validator

import org.junit.platform.suite.api.SelectPackages
import org.junit.platform.suite.api.Suite
import org.junit.platform.suite.api.SuiteDisplayName

@Suite
@SuiteDisplayName("Domain validators test suite")
@SelectPackages("com.eurekup.lunegate.domain.validator")
class ValidatorsTestSuite {
}