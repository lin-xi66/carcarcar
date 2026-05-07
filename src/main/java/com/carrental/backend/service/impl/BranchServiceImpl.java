package com.carrental.backend.service.impl;

import com.carrental.backend.dto.BranchCreateRequest;
import com.carrental.backend.dto.BranchUpdateRequest;
import com.carrental.backend.entity.Branch;
import com.carrental.backend.mapper.BranchMapper;
import com.carrental.backend.service.BranchService;
import com.carrental.backend.vo.BranchVO;
import com.carrental.backend.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class BranchServiceImpl implements BranchService {

    // 区级别关键字优先匹配（精度更高），找不到再按城市匹配
    private static final Map<String, double[]> DISTRICT_COORDS = Map.ofEntries(
        // 北京各区
        Map.entry("朝阳区",   new double[]{39.9218, 116.4434}),
        Map.entry("海淀区",   new double[]{39.9601, 116.2980}),
        Map.entry("东城区",   new double[]{39.9284, 116.4164}),
        Map.entry("西城区",   new double[]{39.9120, 116.3659}),
        Map.entry("丰台区",   new double[]{39.8585, 116.2868}),
        Map.entry("石景山区", new double[]{39.9146, 116.2219}),
        Map.entry("通州区",   new double[]{39.9024, 116.6570}),
        Map.entry("昌平区",   new double[]{40.2207, 116.2312}),
        // 上海各区
        Map.entry("浦东新区", new double[]{31.2224, 121.5441}),
        Map.entry("静安区",   new double[]{31.2282, 121.4481}),
        Map.entry("黄浦区",   new double[]{31.2305, 121.4825}),
        Map.entry("徐汇区",   new double[]{31.1886, 121.4368}),
        Map.entry("长宁区",   new double[]{31.2203, 121.4247}),
        Map.entry("普陀区",   new double[]{31.2494, 121.3955}),
        Map.entry("虹口区",   new double[]{31.2645, 121.5051}),
        Map.entry("杨浦区",   new double[]{31.2599, 121.5255}),
        // 广州各区
        Map.entry("天河区",   new double[]{23.1302, 113.3625}),
        Map.entry("越秀区",   new double[]{23.1280, 113.2705}),
        Map.entry("荔湾区",   new double[]{23.1261, 113.2434}),
        Map.entry("海珠区",   new double[]{23.0838, 113.3179}),
        Map.entry("白云区",   new double[]{23.1578, 113.2733}),
        Map.entry("番禺区",   new double[]{22.9379, 113.3840}),
        // 深圳各区
        Map.entry("南山区",   new double[]{22.5328, 113.9301}),
        Map.entry("福田区",   new double[]{22.5415, 114.0613}),
        Map.entry("罗湖区",   new double[]{22.5489, 114.1313}),
        Map.entry("宝安区",   new double[]{22.5555, 113.8830}),
        Map.entry("龙岗区",   new double[]{22.7206, 114.2477}),
        // 成都各区
        Map.entry("武侯区",   new double[]{30.5823, 104.0429}),
        Map.entry("锦江区",   new double[]{30.5984, 104.0982}),
        Map.entry("青羊区",   new double[]{30.6745, 104.0617}),
        Map.entry("金牛区",   new double[]{30.6914, 104.0502}),
        Map.entry("成华区",   new double[]{30.6591, 104.1019}),
        Map.entry("高新区",   new double[]{30.5407, 104.0654}),
        // 杭州各区
        Map.entry("西湖区",   new double[]{30.2592, 120.1303}),
        Map.entry("上城区",   new double[]{30.2413, 120.1617}),
        Map.entry("拱墅区",   new double[]{30.3191, 120.1390}),
        Map.entry("余杭区",   new double[]{30.4193, 120.2985}),
        Map.entry("萧山区",   new double[]{30.1834, 120.2646}),
        // 武汉各区
        Map.entry("江岸区",   new double[]{30.6178, 114.3030}),
        Map.entry("江汉区",   new double[]{30.6005, 114.2792}),
        Map.entry("硚口区",   new double[]{30.5850, 114.2144}),
        Map.entry("汉阳区",   new double[]{30.5544, 114.2716}),
        Map.entry("武昌区",   new double[]{30.5554, 114.3162}),
        Map.entry("青山区",   new double[]{30.6401, 114.3984}),
        Map.entry("洪山区",   new double[]{30.5002, 114.3426}),
        Map.entry("江夏区",   new double[]{30.3752, 114.3188})
    );

    // 城市级别兜底
    private static final Map<String, double[]> CITY_COORDS = Map.ofEntries(
        Map.entry("北京",  new double[]{39.9042, 116.4074}),
        Map.entry("上海",  new double[]{31.2304, 121.4737}),
        Map.entry("广州",  new double[]{23.1291, 113.2644}),
        Map.entry("深圳",  new double[]{22.5431, 114.0579}),
        Map.entry("成都",  new double[]{30.5728, 104.0668}),
        Map.entry("杭州",  new double[]{30.2741, 120.1551}),
        Map.entry("武汉",  new double[]{30.5928, 114.3055}),
        Map.entry("南京",  new double[]{32.0603, 118.7969}),
        Map.entry("西安",  new double[]{34.3416, 108.9398}),
        Map.entry("重庆",  new double[]{29.5630, 106.5516}),
        Map.entry("天津",  new double[]{39.3434, 117.3616}),
        Map.entry("苏州",  new double[]{31.2990, 120.5853}),
        Map.entry("郑州",  new double[]{34.7466, 113.6254}),
        Map.entry("长沙",  new double[]{28.2282, 112.9388}),
        Map.entry("青岛",  new double[]{36.0671, 120.3826}),
        Map.entry("沈阳",  new double[]{41.8057, 123.4315}),
        Map.entry("厦门",  new double[]{24.4798, 118.0894}),
        Map.entry("福州",  new double[]{26.0745, 119.2965}),
        Map.entry("合肥",  new double[]{31.8206, 117.2272}),
        Map.entry("济南",  new double[]{36.6512, 117.1201})
    );

    private final BranchMapper branchMapper;

    public BranchServiceImpl(BranchMapper branchMapper) {
        this.branchMapper = branchMapper;
    }

    @Override
    public List<BranchVO> getAllBranches() {
        return branchMapper.selectAll().stream()
                .map(b -> {
                    double[] coords = resolveCoords(b.getLocation());
                    return new BranchVO(b.getId(), b.getLocation(), coords[0], coords[1]);
                })
                .toList();
    }

    @Override
    public Branch getBranchById(Integer id) {
        Branch branch = branchMapper.selectById(id);
        if (branch == null) {
            throw new BusinessException(404, "网点不存在");
        }
        return branch;
    }

    @Override
    @Transactional
    public Branch createBranch(BranchCreateRequest request) {
        checkLocationUnique(request.getLocation());

        Branch branch = new Branch();
        branch.setLocation(request.getLocation());

        branchMapper.insert(branch);
        return branch;
    }

    @Override
    @Transactional
    public Branch updateBranch(Integer id, BranchUpdateRequest request) {
        Branch branch = getBranchById(id);

        if (request.getLocation() != null && !branch.getLocation().equals(request.getLocation())) {
            checkLocationUnique(request.getLocation());
            branch.setLocation(request.getLocation());
        }

        branchMapper.updateById(branch);
        return branch;
    }

    @Override
    @Transactional
    public void deleteBranch(Integer id) {
        getBranchById(id);
        branchMapper.deleteById(id);
    }

    private void checkLocationUnique(String location) {
        if (branchMapper.selectByLocation(location) != null) {
            throw new BusinessException(400, "网点位置已存在");
        }
    }

    private double[] resolveCoords(String location) {
        if (location == null) return new double[]{39.9042, 116.4074};
        // 优先匹配区级坐标（更精确）
        for (Map.Entry<String, double[]> entry : DISTRICT_COORDS.entrySet()) {
            if (location.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        // 再匹配市级坐标
        for (Map.Entry<String, double[]> entry : CITY_COORDS.entrySet()) {
            if (location.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        // 默认返回中国地理中心附近（陕西）
        return new double[]{34.3416, 108.9398};
    }
}
