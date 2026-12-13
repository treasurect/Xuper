package com.treasure.xuper.ui.more

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.treasure.basic.base.BaseFragment
import com.treasure.basic.utils.ToastUtils
import com.treasure.xuper.databinding.FragmentMoreBinding

class MoreFeatureFragment : BaseFragment() {

    private var binding: FragmentMoreBinding? = null

    private val features = listOf(
        FeatureItem("🖼️", "一句话生成图片"),
        FeatureItem("🎨", "图片转漫画风格"),
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val viewBinding = FragmentMoreBinding.inflate(inflater, container, false)
        binding = viewBinding
        return viewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val viewBinding = binding ?: return

        viewBinding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        viewBinding.recyclerFeatures.layoutManager = GridLayoutManager(requireContext(), 4)
        viewBinding.recyclerFeatures.adapter = MoreFeatureAdapter(features) { feature ->
            ToastUtils.show("${feature.name}功能预留")
        }
    }

    override fun onDestroyView() {
        binding?.recyclerFeatures?.adapter = null
        binding = null
        super.onDestroyView()
    }
}
