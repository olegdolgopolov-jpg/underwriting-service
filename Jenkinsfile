// https://boozallen.github.io/sdp-docs/sdp-libraries/libraries/github_enterprise.html

on_pull_request {
  parallel(
    "Linting": { lint() },
    "Testing": {
       coverage "build_agent"
       sonar_scan dev
     },
  )
}

on_change to: develop, {
  coverage "dev"
  sonar_scan dev
  build_in dev
  deploy_to dev
  sync_app dev
}

on_change to: main, {
  coverage "staging"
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
