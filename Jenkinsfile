// https://boozallen.github.io/sdp-docs/sdp-libraries/libraries/github_enterprise.html

on_pull_request {
  parallel "Lint": { lint_ktlint() },
           "Build": { coverage() }
  sonar_scan dev
}

on_change to: develop, {
  coverage()
  sonar_scan dev
  build_in dev
  deploy_to dev
  sync_app dev
  //TODO: Add E2E Tests
}

on_change to: main, {
  coverage()
  sonar_scan staging
  build_in staging
  deploy_to staging
  sync_app staging
  //TODO: Add E2E Tests
}

on_change to: production, {
  build_in prod
  deploy_to prod
}
