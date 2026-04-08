libraries {
  kotlin {
    repository = "template-service"
    registry = "151712667821.dkr.ecr.eu-central-1.amazonaws.com"
    JUNIT_REPORT_PATH = "**/build/test-results/**/*.xml"
    JACOCO_REPORT_PATH = "application/build/reports/jacoco/jacocoRootReport.xml"
  }
  git {
    github
  }
  argocd {
    app_name = "leads-service"
    server = "argocd.dev.huspy.net"
  }
  sdp
  sonarqube {
    key = "huspy_template-service"
    language = "kotlin"
    SONAR_URL = "https://sonarcloud.io"
    SONAR_ORGANIZATION = "huspy"
    tests = "**/src/test/kotlin/**"
    coverage {
      report = "application/build/reports/jacoco/jacocoRootReport.xml"
    }
  }
}

application_environments {
  blue{
    short_name = "blue"
  }
  dev {
    short_name = "dev"
  }
  prod {
    short_name = "prod"
  }
  staging {
    short_name = "staging"
  }
}

keywords {
  develop = /^develop$/
  main = /^main$/
  production = /^v\d+\.\d+\.\d+/
}


