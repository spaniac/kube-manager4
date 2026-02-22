import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import type {
  Pipeline,
  CreatePipelineRequest,
  PipelineRun,
  GitRepository,
  CreateGitRepositoryRequest,
  ArgoCDApplication,
} from '../types/devops';

export const devopsApi = {
  listPipelines: async (params?: PageParams): Promise<PageResponse<Pipeline>> => {
    const response = await apiClient
      .get('devops/pipelines', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<Pipeline>>>();
    return response.data;
  },

  getPipeline: async (pipelineId: string): Promise<Pipeline> => {
    const response = await apiClient
      .get(`devops/pipelines/${pipelineId}`)
      .json<ApiResponse<Pipeline>>();
    return response.data;
  },

  createPipeline: async (request: CreatePipelineRequest): Promise<Pipeline> => {
    const response = await apiClient
      .post('devops/pipelines', { json: request })
      .json<ApiResponse<Pipeline>>();
    return response.data;
  },

  deletePipeline: async (pipelineId: string): Promise<void> => {
    await apiClient.delete(`devops/pipelines/${pipelineId}`);
  },

  runPipeline: async (pipelineId: string): Promise<PipelineRun> => {
    const response = await apiClient
      .post(`devops/pipelines/${pipelineId}/runs`)
      .json<ApiResponse<PipelineRun>>();
    return response.data;
  },

  listPipelineRuns: async (
    pipelineId: string,
    params?: PageParams,
  ): Promise<PageResponse<PipelineRun>> => {
    const response = await apiClient
      .get(`devops/pipelines/${pipelineId}/runs`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<PageResponse<PipelineRun>>>();
    return response.data;
  },

  listGitRepositories: async (params?: PageParams): Promise<PageResponse<GitRepository>> => {
    const response = await apiClient
      .get('devops/git-repositories', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<GitRepository>>>();
    return response.data;
  },

  createGitRepository: async (request: CreateGitRepositoryRequest): Promise<GitRepository> => {
    const response = await apiClient
      .post('devops/git-repositories', { json: request })
      .json<ApiResponse<GitRepository>>();
    return response.data;
  },

  deleteGitRepository: async (repoId: string): Promise<void> => {
    await apiClient.delete(`devops/git-repositories/${repoId}`);
  },

  listArgoCDApplications: async (params?: PageParams): Promise<PageResponse<ArgoCDApplication>> => {
    const response = await apiClient
      .get('devops/argocd/applications', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<ArgoCDApplication>>>();
    return response.data;
  },

  syncArgoCDApplication: async (appName: string): Promise<ArgoCDApplication> => {
    const response = await apiClient
      .post(`devops/argocd/applications/${appName}/sync`)
      .json<ApiResponse<ArgoCDApplication>>();
    return response.data;
  },
};
