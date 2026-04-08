jte{
  // https://jenkinsci.github.io/templating-engine-plugin/2.5.3/concepts/advanced/overloading-steps/
  permissive_initialization = true // pipeline will fail if not set
}

libraries {
  kotlin {
    repository = "template-service"
    registry = "151712667821.dkr.ecr.eu-central-1.amazonaws.com"
    JUNIT_REPORT_PATH = "**/build/test-results/**/*.xml"
    JACOCO_REPORT_PATH = "application/build/reports/jacoco/jacocoRootReport.xml"
    lint {
      report = "**/reports/ktlint/**/*.xml"
    }
  }
  git {
    github
  }
  argocd {
    app_name = "template-service"
    server = "argocd.dev.huspy.net"
  }
  sdp
  sonarqube {
    key = "huspy_huspy-spring-template"
    language = "kotlin"
    SONAR_URL = "https://sonarcloud.io"
    SONAR_ORGANIZATION = "huspy"
    tests = "**/*Test.kt"
    coverage {
      report = "application/build/reports/jacoco/jacocoRootReport.xml"
      exclusions = "**/com/huspy/template/Application.kt,**/testFixtures/**,**/com/huspy/**/*Properties.kt"
    }
  }
}

application_environments {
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
