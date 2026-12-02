import { userFeature } from './users/feature.js'
import { competencyFeature } from './competency/feature.js'
import { trainingFeature } from './training/feature.js'
import { practiceFeature } from './practice/feature.js'
import { assessmentFeature } from './assessment/feature.js'
import { analyticsFeature } from './analytics/feature.js'
import { recommendationFeature } from './recommendation/feature.js'
import { certificationFeature } from './certification/feature.js'
import { practiceFeature } from './practice/feature.js'
import { assessmentFeature } from './assessment/feature.js'

export const featureModules = [userFeature, competencyFeature, trainingFeature, practiceFeature, assessmentFeature, analyticsFeature, recommendationFeature, certificationFeature, practiceFeature, assessmentFeature]
export const modulePages = featureModules.flatMap(feature => feature.pages.map(page => ({ feature, page })))
