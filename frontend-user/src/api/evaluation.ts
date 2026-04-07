import request from './request'
import type { EvaluationRequest, Evaluation } from '@/types'

export const evaluationApi = {
  create(data: EvaluationRequest): Promise<Evaluation> {
    return request.post('/evaluations', data)
  }
}
