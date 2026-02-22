import { apiClient } from '@/lib/api/client';
import { toPageResponse } from '@/lib/api/types';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import type {
  EdgeNode,
  EdgeNodeDetail,
  EdgeDevice,
  EdgeDeviceDetail,
  DeviceModel,
  CreateDeviceModelRequest,
  OnboardingToken,
  CloudStreamStatus,
} from '../types/edge';

export const edgeApi = {
  listNodes: async (params?: PageParams): Promise<PageResponse<EdgeNode>> => {
    const response = await apiClient
      .get('edge/nodes', { searchParams: params as Record<string, string> })
      .json<ApiResponse<EdgeNode[]>>();
    return toPageResponse(response.data);
  },

  getNode: async (nodeName: string): Promise<EdgeNodeDetail> => {
    const response = await apiClient
      .get(`edge/nodes/${nodeName}`)
      .json<ApiResponse<EdgeNodeDetail>>();
    return response.data;
  },

  onboardNode: async (clusterId: number): Promise<OnboardingToken> => {
    const response = await apiClient
      .post('edge/nodes/onboard', { json: { clusterId } })
      .json<ApiResponse<OnboardingToken>>();
    return response.data;
  },

  listDevices: async (params?: PageParams): Promise<PageResponse<EdgeDevice>> => {
    const response = await apiClient
      .get('edge/devices', { searchParams: params as Record<string, string> })
      .json<ApiResponse<EdgeDevice[]>>();
    return toPageResponse(response.data);
  },

  getDevice: async (deviceName: string): Promise<EdgeDeviceDetail> => {
    const response = await apiClient
      .get(`edge/devices/${deviceName}`)
      .json<ApiResponse<EdgeDeviceDetail>>();
    return response.data;
  },

  updateDeviceProperties: async (
    deviceName: string,
    desiredProperties: Record<string, string>,
  ): Promise<void> => {
    await apiClient.put(`edge/devices/${deviceName}/properties`, {
      json: { desiredProperties },
    });
  },

  listDeviceModels: async (params?: PageParams): Promise<PageResponse<DeviceModel>> => {
    const response = await apiClient
      .get('edge/device-models', { searchParams: params as Record<string, string> })
      .json<ApiResponse<DeviceModel[]>>();
    return toPageResponse(response.data);
  },

  createDeviceModel: async (request: CreateDeviceModelRequest): Promise<DeviceModel> => {
    const response = await apiClient
      .post('edge/device-models', { json: request })
      .json<ApiResponse<DeviceModel>>();
    return response.data;
  },

  deleteDeviceModel: async (modelName: string): Promise<void> => {
    await apiClient.delete(`edge/device-models/${modelName}`);
  },

  getCloudStreamStatus: async (): Promise<CloudStreamStatus> => {
    const response = await apiClient
      .get('edge/cloudstream/status')
      .json<ApiResponse<CloudStreamStatus>>();
    return response.data;
  },
};
